package org.pockettts.android.engine

import java.time.LocalDate
import java.time.YearMonth

internal object GermanSpokenNumbers {
    private val months = listOf("Januar", "Februar", "März", "April", "Mai", "Juni", "Juli",
        "August", "September", "Oktober", "November", "Dezember")
    private val monthNames = months.joinToString("|")
    private val namedDate = Regex("""([0-9]{1,2})\.[ \t\u00a0]+($monthNames)(?:[ \t\u00a0]+([0-9]{4})(?![\p{L}\p{N}_]|[.,:/-][0-9]))?""",
        RegexOption.IGNORE_CASE)
    private val dottedDate = Regex("""([0-9]{1,2})\.([0-9]{1,2})\.([0-9]{4})""")
    private val isoDate = Regex("""([0-9]{4})-([0-9]{2})-([0-9]{2})""")
    private val shortDate = Regex("""([0-9]{1,2})\.([0-9]{1,2})""")
    private val integer = """(?:0|[1-9][0-9]{0,14}|[1-9][0-9]{0,2}(?:\.[0-9]{3}){1,4})"""
    private val number = Regex("""([+\-−]?)($integer)(?:,([0-9]{1,12}))?""")
    private val quantity = Regex(
        """${number.pattern}[ \t\u00a0\u202f]*((?-i:${GermanUnits.pattern}))(?![\p{L}\p{N}_/²³^]|[.-][\p{L}\p{N}_])"""
    )
    private val euroRange = Regex(
        """(?<![\p{L}\p{N}_.,:/+\-–−@])(${number.pattern})[ \t\u00a0\u202f]*(?:bis\b|[–—-])[ \t\u00a0\u202f]*""" +
            """(?=${number.pattern}[ \t\u00a0\u202f]*(?:€|EUR|Euro)(?![\p{L}\p{N}_]))"""
    )
    private val prefixPrice = Regex("""(?:€|EUR)[ \t\u00a0\u202f]*(${number.pattern})(?![\p{L}\p{N}_/]|[.,][0-9])""")
    private val wordsOrNumbers = Regex(
        """(?:https?://|www\.)\S+|(?<![\p{L}\p{N}_])${namedDate.pattern}(?![\p{L}\p{N}_])|(?<![\p{L}\p{N}_.,:/+\-–−@])(?:${quantity.pattern}|${prefixPrice.pattern})|[+\-−]?[\p{L}\p{N}_]+(?:[.,:/+\-–−@][\p{L}\p{N}_]+)*[.)]?""",
        RegexOption.IGNORE_CASE
    )
    private val dateCue = Regex("""(?iu)\b(am|vom|zum|seit|bis|ab|den|dem|des|der)\s+$""")
    private val ordinalCue = Regex(
        """(?iu)\b(der|die|das|den|dem|des|am|im|vom|zum|zur|beim|aufs|ins|ans|ein|eine|einer|einem|einen|eines|mein|dein|sein|ihr|unser)\s+$"""
    )
    private val versionCue = Regex("""(?iu)\b(version|build|release|firmware|rev|v)\s+$""")
    private val masculineNouns = setOf("platz", "schritt", "punkt", "abschnitt", "teil", "tag", "stock", "rang", "vers")
    private val otherHeadingNouns = setOf("runde", "folge", "etage", "seite", "kapitel", "mal", "quartal", "woche")

    fun normalize(text: String): String {
        val expanded = if ('€' in text || "EUR" in text || "Euro" in text) {
            euroRange.replace(text) { it.groupValues[1] + " € bis " }
        } else text
        return normalizeTokens(expanded)
    }

    private fun normalizeTokens(text: String): String = wordsOrNumbers.replace(text) { match ->
        val start = match.range.first
        val before = text.substring((start - 32).coerceAtLeast(0), start)
        val value = prefixPrice.matchEntire(match.value)?.let { it.groupValues[1] + " €" } ?: match.value
        if (value.first().isLetter() || value.first() == '_') return@replace value
        if (text.getOrNull(start - 1)?.let { it in ".,:/@_" } == true || versionCue.containsMatchIn(before)) {
            return@replace value
        }
        val suffix = value.last().takeIf { it == '.' || it == ')' }
        val core = if (suffix == null) value else value.dropLast(1)
        SpokenHouseNumbers.find(core, text, match.range)?.let { (number, letter) ->
            return@replace SpokenNumbers.german(number) + " " + letter + suffix?.toString().orEmpty()
        }
        quantity.matchEntire(value)?.let { quantityMatch ->
            val (_, sign, whole, fraction, symbol) = quantityMatch.groupValues
            val integerValue = whole.replace(".", "").toLong()
            val isOne = integerValue == 1L && fraction.isEmpty()
            val spokenUnit = GermanUnits.spellOut(symbol, isOne)
            if (fraction.length in 1..2 && (spokenUnit == "Euro" || spokenUnit.startsWith("Euro pro "))) {
                return@replace signWord(sign) + euroPrice(integerValue, fraction) + spokenUnit.removePrefix("Euro")
            }
            return@replace if (isOne) signWord(sign) + spokenUnit
                else speakNumber(sign, integerValue, fraction) + " " + spokenUnit
        }

        val dateEnding = when (dateCue.find(before)?.groupValues?.get(1)?.lowercase()) {
            "am", "vom", "zum", "seit", "bis", "ab", "den", "dem", "des" -> "en"
            else -> "e"
        }
        val dateParts = dottedDate.matchEntire(core)?.groupValues
        val isoParts = isoDate.matchEntire(core)?.groupValues
        val named = namedDate.matchEntire(core)?.groupValues
        val short = if (dateCue.containsMatchIn(before)) shortDate.matchEntire(core)?.groupValues else null
        when {
            dateParts != null -> date(dateParts[1], dateParts[2].toInt(), dateParts[3], dateEnding)
            isoParts != null -> date(isoParts[3], isoParts[2].toInt(), isoParts[1], dateEnding)
            named != null -> date(named[1], months.indexOfFirst { it.equals(named[2], true) } + 1, named[3], dateEnding)
            short != null -> date(short[1], short[2].toInt(), "", dateEnding)
            else -> null
        }?.let { return@replace it + if (short != null && suffix == '.') "" else suffix?.toString().orEmpty() }
        if (dateParts != null || isoParts != null || named != null || short != null) return@replace value

        val parsed = number.matchEntire(core) ?: return@replace value
        val (_, sign, whole, fraction) = parsed.groupValues
        val integerValue = whole.replace(".", "").toLong()
        val end = match.range.last + 1
        if (suffix != null && sign.isEmpty() && fraction.isEmpty() && '.' !in whole && integerValue > 0) {
            val lineEnd = text.indexOf('\n', end).takeIf { it >= 0 } ?: text.length
            val restOfLine = text.substring(end, lineEnd).trimStart()
            val nextWord = restOfLine.takeWhile { it.isLetter() }.lowercase()
            val atLineStart = text.substring(text.lastIndexOf('\n', start - 1) + 1, start).isBlank()
            val separated = text.getOrNull(end)?.let { it == ' ' || it == '\t' || it == '\u00a0' } == true
            if (atLineStart && restOfLine.isEmpty() && suffix == '.') {
                return@replace ordinalStem(integerValue) + "ens."
            }
            if ((atLineStart || before.trimEnd().endsWith(':')) && separated && restOfLine.isNotEmpty() &&
                (suffix == ')' || nextWord !in masculineNouns && nextWord !in otherHeadingNouns)) {
                return@replace ordinalStem(integerValue) + "ens,"
            }
            if (suffix == '.' && separated && nextWord.isNotEmpty()) {
                val cue = ordinalCue.find(before)?.groupValues?.get(1)?.lowercase()
                val ending = when (cue) {
                    "dem", "den", "des", "am", "im", "vom", "zum", "zur", "beim", "einer", "einem", "einen", "eines" -> "en"
                    "aufs", "ins", "ans" -> "e"
                    "ein", "mein", "dein", "sein", "ihr", "unser" -> when (nextWord) {
                        in masculineNouns -> "er"
                        "mal", "kapitel", "quartal" -> "es"
                        else -> "e"
                    }
                    null -> when (nextWord) {
                        in masculineNouns -> "er"
                        "mal", "kapitel", "quartal" -> "es"
                        in otherHeadingNouns -> "e"
                        else -> null
                    }
                    else -> "e"
                }
                if (ending != null) return@replace ordinalStem(integerValue) + ending
            }
        }

        speakNumber(sign, integerValue, fraction) + suffix?.toString().orEmpty()
    }

    private fun euroPrice(euros: Long, fraction: String): String {
        val cents = fraction.padEnd(2, '0').toLong()
        fun count(n: Long) = if (n == 1L) "ein" else SpokenNumbers.german(n)
        return buildList {
            if (euros != 0L || cents == 0L) add(count(euros) + " Euro")
            if (cents != 0L) add(count(cents) + " Cent")
        }.joinToString(" ")
    }

    private fun speakNumber(sign: String, number: Long, fraction: String): String {
        val decimal = if (fraction.isEmpty()) "" else " Komma " +
            fraction.map { SpokenNumbers.german(it.digitToInt().toLong()) }.joinToString(" ")
        return signWord(sign) + SpokenNumbers.german(number) + decimal
    }

    private fun signWord(sign: String): String = when (sign) {
        "+" -> "plus "
        "-", "−" -> "minus "
        else -> ""
    }

    private fun date(dayText: String, month: Int, yearText: String, ending: String): String? {
        val day = dayText.toInt()
        val year = yearText.toIntOrNull()
        if (year == 0) return null
        val valid = runCatching {
            if (year == null) day in 1..YearMonth.of(2000, month).lengthOfMonth()
            else LocalDate.of(year, month, day).dayOfMonth == day
        }.getOrDefault(false)
        if (!valid) return null
        val yearWords = when (year) {
            null -> ""
            in 1100..1999 -> {
                val century = SpokenNumbers.german(year.toLong() / 100)
                val tail = year % 100
                " ${century}hundert" + if (tail == 0) "" else SpokenNumbers.german(tail.toLong())
            }
            else -> " " + SpokenNumbers.german(year.toLong())
        }
        return ordinalStem(day.toLong()) + ending + " " + months[month - 1] + yearWords
    }

    internal fun ordinalStem(value: Long): String = when (value) {
        1L -> "erst"
        3L -> "dritt"
        7L -> "siebt"
        8L -> "acht"
        in 2L..19L -> SpokenNumbers.german(value) + "t"
        else -> SpokenNumbers.german(value) + "st"
    }
}
