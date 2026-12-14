package org.pockettts.android.engine

import com.ibm.icu.text.RuleBasedNumberFormat
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

/** Recognizes written numeric expressions and spells them out in the model's locale. */
internal class LocalizedSpokenNumbers(private val locale: Locale) {
    private val language = locale.language
    private val isEnglish = language == "en"
    private val monthFirst = isEnglish && locale.country in setOf("", "US", "PH")
    private val decimalSeparator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    private val decimal = Regex.escape(decimalSeparator.toString())
    private val grouping = if (decimalSeparator == '.') "," else """[.\u00a0\u202f]"""
    private val integer = """(?:0|[1-9][0-9]{0,14}|[1-9][0-9]{0,2}(?:$grouping[0-9]{3}){1,4})"""
    private val number = Regex("""([+\-−]?)($integer)(?:$decimal([0-9]{1,12}))?""")
    private val quantity = Regex(
        """${number.pattern}[ \t\u00a0\u202f]*((?-i:${LocalizedUnits.pattern}))(?![\p{L}\p{N}_/²³^]|[.-][\p{L}\p{N}_])"""
    )
    private val monthNames = Month.entries.map { it.getDisplayName(TextStyle.FULL, locale) }
    private val monthPattern = monthNames.joinToString("|") { Regex.escape(it) }
    private val dayNumber = if (isEnglish) """([0-9]{1,2})(?:st|nd|rd|th)?""" else """([0-9]{1,2})(?:\.?[ºª])?"""
    private val namedDayFirst = Regex(
        """$dayNumber[ \t]+(?:de[ \t]+|of[ \t]+)?($monthPattern)(?:[ \t]+(?:de[ \t]+)?([0-9]{4})(?![\p{L}\p{N}_]|[.,:/-][0-9]))?""",
        RegexOption.IGNORE_CASE
    )
    private val namedMonthFirst = Regex(
        """($monthPattern)[ \t]+$dayNumber(?:(?:,[ \t]*|[ \t]+)([0-9]{4})(?![\p{L}\p{N}_]|[.,:/-][0-9]))?""",
        RegexOption.IGNORE_CASE
    )
    private val tokens = Regex(buildList {
        add("""(?:https?://|www\.)\S+""")
        if (isEnglish) add("""${namedMonthFirst.pattern}(?![\p{L}\p{N}_])""")
        add("""${namedDayFirst.pattern}(?![\p{L}\p{N}_])""")
        add("""(?<![\p{L}\p{N}_.,:/+\-–−@])${quantity.pattern}""")
        add("""[+\-−]?[\p{L}\p{N}_]+(?:(?:[.,:/+\-–−@]|(?<=[0-9])[\u00a0\u202f](?=[0-9]))[\p{L}\p{N}_]+)*[.)]?""")
    }.joinToString("|"), RegexOption.IGNORE_CASE)
    private val rules by lazy(LazyThreadSafetyMode.NONE) {
        RuleBasedNumberFormat(locale, RuleBasedNumberFormat.SPELLOUT)
    }
    private val ordinalRules by lazy(LazyThreadSafetyMode.NONE) { rules.ruleSetNames.toSet() }

    fun normalize(input: String): String {
        val timed = LocalizedTime.expand(input, language, ::spell)
        val text = LocalizedPrices(language, number, """[+\-−]?$integer(?:$decimal[0-9]{1,12})?""")
            .expand(timed) { sign, value, fraction, feminine ->
                speakNumber(sign, value, fraction, feminine)
            }
        return normalizeTokens(text)
    }

    private fun normalizeTokens(text: String): String = tokens.replace(text) { match ->
        val value = match.value
        val start = match.range.first
        if (text.getOrNull(start - 1)?.let { it in ".,:/@_" } == true) return@replace value
        val before = text.substring((start - 32).coerceAtLeast(0), start)
        if (versionCue.containsMatchIn(before)) return@replace value

        val suffix = value.last().takeIf { it == '.' || it == ')' }
        val core = if (suffix == null) value else value.dropLast(1)
        val punctuation = suffix?.toString().orEmpty()
        val hasArticle = isEnglish && englishArticle.containsMatchIn(before)

        if (isEnglish) {
            namedMonthFirst.matchEntire(core)?.let {
                val (_, month, day, year) = it.groupValues
                return@replace date(day, findMonth(month), year, monthBeforeDay = true)?.plus(punctuation) ?: value
            }
        }
        namedDayFirst.matchEntire(core)?.let {
            val (_, day, month, year) = it.groupValues
            return@replace date(day, findMonth(month), year, monthBeforeDay = false, hasArticle)?.plus(punctuation) ?: value
        }
        if (value.first().isLetter() || value.first() == '_') return@replace value

        isoDate.matchEntire(core)?.let {
            val (_, year, month, day) = it.groupValues
            return@replace date(day, month.toInt(), year, monthFirst, hasArticle)?.plus(punctuation) ?: value
        }
        numericDate.matchEntire(core)?.let {
            val (_, first, separator, second, year) = it.groupValues
            if (isEnglish && separator == ".") return@replace value
            val (day, month) = if (monthFirst) second to first else first to second
            return@replace date(day, month.toInt(), year, monthFirst, hasArticle)?.plus(punctuation) ?: value
        }

        val ordinalPattern = when (language) {
            "en" -> englishOrdinal
            "es" -> spanishOrdinal
            else -> romanceOrdinal
        }
        val lexicalOrdinal = ordinalPattern.matchEntire(core)
        if (lexicalOrdinal != null) {
            val (_, digits, marker) = lexicalOrdinal.groupValues
            val n = digits.toLong()
            val canonicalMarker = marker.lowercase(Locale.ROOT)
            if (isEnglish && canonicalMarker != englishOrdinalSuffix(n)) return@replace value
            return@replace ordinal(n, canonicalMarker == "ª", canonicalMarker == "er")?.plus(punctuation) ?: value
        }
        if (isEnglish) {
            englishHouseNumber.matchEntire(core)?.let { houseNumber ->
                // A letter in a street address is part of the house number.
                if (englishStreetAfter.matchesAt(text, match.range.last + 1) ||
                    englishStreetBefore.containsMatchIn(before)
                ) {
                    val (_, digits, letter) = houseNumber.groupValues
                    return@replace speakNumber("", digits.toLong(), "") + " " + letter.uppercase(Locale.ROOT) + punctuation
                }
            }
        }
        quantity.matchEntire(value)?.let {
            val (_, sign, whole, fraction, symbol) = it.groupValues
            val n = digits(whole)
            val quantityValue = BigDecimal(if (fraction.isEmpty()) n.toString() else "$n.$fraction")
            val unit = LocalizedUnits.words(symbol, quantityValue, locale) ?: return@replace value
            val feminine = if (symbol == "%" || symbol == "‰") null else symbol in feminineUnits
            return@replace speakNumber(sign, n, fraction, feminine) + " " + unit
        }
        val parsed = number.matchEntire(core) ?: return@replace value
        val (_, sign, whole, fraction) = parsed.groupValues
        val n = digits(whole)
        if (n > 0 && suffix != null && sign.isEmpty() && fraction.isEmpty() && whole.all { it in '0'..'9' }) {
            val lineStart = text.lastIndexOf('\n', start - 1) + 1
            val after = text.getOrNull(match.range.last + 1)
            val atListStart = text.substring(lineStart, start).isBlank() || before.trimEnd().endsWith(':')
            if (atListStart && (after == null || after.isWhitespace())) {
                ordinal(n)?.let { return@replace it + if (after == null || after == '\n') "." else "," }
            }
        }
        speakNumber(sign, n, fraction) + punctuation
    }

    private fun digits(text: String): Long = text.filter { it in '0'..'9' }.toLong()

    private fun speakNumber(sign: String, value: Long, fraction: String, feminine: Boolean? = null): String {
        val prefix = when (sign) {
            "-", "−" -> when (language) {
                "it" -> "meno "
                "es" -> "menos "
                "pt" -> "menos "
                else -> "minus "
            }
            "+" -> when (language) {
                "it" -> "più "
                "es" -> "más "
                "pt" -> "mais "
                else -> "plus "
            }
            else -> ""
        }
        val rule = when {
            isEnglish || fraction.isNotEmpty() || feminine == null -> "%spellout-numbering"
            feminine -> "%spellout-cardinal-feminine"
            else -> "%spellout-cardinal-masculine"
        }
        val separator = when (language) {
            "it" -> " virgola "
            "es" -> " coma "
            "pt" -> " vírgula "
            else -> " point "
        }
        val decimals = if (fraction.isEmpty()) "" else separator +
            fraction.map { spell(it.digitToInt().toLong(), "%spellout-numbering") }.joinToString(" ")
        return prefix + spell(value, rule) + decimals
    }

    private fun spell(number: Long, rule: String): String = rules.format(number, rule).replace("\u00ad", "")

    private fun ordinal(number: Long, feminine: Boolean = false, adjective: Boolean = false): String? {
        val rule = when {
            isEnglish -> "%spellout-ordinal"
            feminine -> "%spellout-ordinal-feminine"
            adjective -> "%spellout-ordinal-masculine-adjective"
            else -> "%spellout-ordinal-masculine"
        }
        if (rule !in ordinalRules) return null
        return spell(number, rule).takeIf { text -> text.none { it.isDigit() } }
    }

    private fun findMonth(name: String): Int = monthNames.indexOfFirst { it.equals(name, ignoreCase = true) } + 1

    private fun date(dayText: String, month: Int, yearText: String, monthBeforeDay: Boolean, hasArticle: Boolean = false): String? {
        val day = dayText.toInt()
        val year = yearText.toIntOrNull()
        if (year == 0) return null
        if (runCatching { LocalDate.of(year ?: 2000, month, day) }.isFailure) return null
        val monthName = monthNames[month - 1]
        val dayWords = if (isEnglish || day == 1) ordinal(day.toLong()) ?: return null
            else spell(day.toLong(), "%spellout-numbering")
        val yearWords = year?.let { spell(it.toLong(), "%spellout-numbering") }
        val dayAndMonth = when {
            monthBeforeDay -> "$monthName $dayWords"
            isEnglish -> (if (hasArticle) "" else "the ") + "$dayWords of $monthName"
            language == "es" || language == "pt" -> "$dayWords de $monthName"
            else -> "$dayWords $monthName"
        }
        val yearJoiner = when {
            monthBeforeDay -> ", "
            language == "es" || language == "pt" -> " de "
            else -> " "
        }
        return dayAndMonth + (yearWords?.let { yearJoiner + it } ?: "")
    }

    private fun englishOrdinalSuffix(number: Long): String {
        if (number % 100 in 11L..13L) return "th"
        return when (number % 10) {
            1L -> "st"
            2L -> "nd"
            3L -> "rd"
            else -> "th"
        }
    }

    private companion object {
        val versionCue = Regex("""(?iu)\b(version|versión|versão|versione|build|release|firmware|rev|v)\s+$""")
        val englishArticle = Regex("""(?i)\bthe\s+$""")
        val isoDate = Regex("""([0-9]{4})-([0-9]{2})-([0-9]{2})""")
        val numericDate = Regex("""([0-9]{1,2})([/.-])([0-9]{1,2})\2([0-9]{4})""")
        val englishOrdinal = Regex("""([1-9][0-9]{0,14})(st|nd|rd|th)""", RegexOption.IGNORE_CASE)
        val englishHouseNumber = Regex("""([1-9][0-9]{0,5})\h*([A-Za-z])""")
        private const val streetWord = """(?:\p{Lu}[\p{L}\p{M}'’.-]*|[0-9]{1,3}(?i:st|nd|rd|th))"""
        private const val streetType = """(?i:street|st|road|rd|avenue|ave|lane|ln|drive|dr|court|ct|place|pl|boulevard|blvd|terrace|ter|crescent|cres|way)\b"""
        private const val streetName = """(?:$streetWord\h+){1,5}$streetType"""
        val englishStreetAfter = Regex("""\h*,?\h+$streetName""")
        val englishStreetBefore = Regex("""\b$streetName(?:\.?\h*,\h*|\h+)$""")
        val spanishOrdinal = Regex("""([1-9][0-9]{0,14})\.?(º|ª|(?<=\.)er)""", RegexOption.IGNORE_CASE)
        val romanceOrdinal = Regex("""([1-9][0-9]{0,14})\.?(º|ª)""")
        val feminineUnits = setOf("t", "s", "ms", "min", "h", "Wh", "kWh")
    }
}
