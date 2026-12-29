package org.pockettts.android.engine

import java.math.BigDecimal
import java.util.Locale

/** Bible references have already been expanded by SpokenText. Keep ratios and identifiers intact. */
internal object LocalizedTime {
    private const val gap = """[ \t\u00a0\u202f]*"""
    private const val start = """(?<![\p{L}\p{N}_.,:/-])"""
    private const val time = """([01]?[0-9]|2[0-3]):([0-5][0-9])"""
    private const val end = """(?![\p{L}\p{N}_:/]|[.,][0-9])"""
    private val range = Regex("""${start}$time$gap[–—-]$gap$time$end""")
    private val clock = Regex("""${start}$time(?:$gap([ap]\.?m)(?!\p{L}))?$end""", RegexOption.IGNORE_CASE)
    private val duration = Regex(
        """${start}([0-9]{1,2}):([0-5][0-9])$gap(min|minutes?|minutos?|minut[oi]|h|hours?|horas?|or[ae])\b""",
        RegexOption.IGNORE_CASE
    )
    private val dotted = Regex("""${start}([01]?[0-9]|2[0-3])\.([0-5][0-9])(?=$gap[ap]\.?m\b)""", RegexOption.IGNORE_CASE)
    private val hourMarker = Regex("""${start}([01]?[0-9]|2[0-3])h([0-5][0-9])$end""")
    private val italianOne = Regex("""(?i)\b(alle|dalle) una\b""")
    private const val polishContext = """(?:\b(o|od|do|na|przed|po|między)\h+)?"""
    private val polishClock = Regex(
        """${start}$polishContext(?:(godz\.|godzina)\h*)?([01]?[0-9]|2[0-3])([:.])([0-5][0-9])$end""",
        RegexOption.IGNORE_CASE
    )
    private val polishRange = Regex(
        """${start}(?:\b(od|między)\h+)?$time(?:$gap[–—-]$gap|\h+(do|a)\h+)$time$end""",
        RegexOption.IGNORE_CASE
    )
    private val polishDuration = Regex(
        """${start}([0-9]{1,2}):([0-5][0-9])$gap(h|godz\.|godzin[ay]?|min(?:ut[ay]?)?)(?!\p{L})""",
        RegexOption.IGNORE_CASE
    )
    private val polishRatio = Regex(
        """(?iu)\b(wynik|stosunek|proporcj[ae]|skala|format):?\h+([0-9]{1,6})\h*:\h*([0-9]{1,6})(?![\p{L}\p{N}_:])"""
    )

    fun expand(text: String, language: String, spell: (Long, String) -> String): String {
        if (language == "pl") return expandPolish(text, spell)
        if (':' !in text && !(if (language == "en") '.' in text else 'h' in text)) return text
        val english = language == "en"
        val and = when (language) { "en" -> "and"; "es" -> "y"; else -> "e" }
        val periods = when (language) {
            "es" -> listOf("hora", "horas", "minuto", "minutos", "segundo", "segundos")
            "it" -> listOf("ora", "ore", "minuto", "minuti", "secondo", "secondi")
            "pt" -> listOf("hora", "horas", "minuto", "minutos", "segundo", "segundos")
            else -> listOf("hour", "hours", "minute", "minutes", "second", "seconds")
        }
        fun count(n: Int, feminine: Boolean = false) = spell(n.toLong(), when {
            english -> "%spellout-numbering"
            feminine -> "%spellout-cardinal-feminine"
            else -> "%spellout-cardinal-masculine"
        })
        fun span(n: Int, index: Int) = count(n, index == 0) + " " + periods[index + if (n == 1) 0 else 1]
        fun read(hour: Int, minute: Int, meridiem: String = ""): String {
            val h = count(hour, true)
            val m = count(minute)
            val result = when {
                english && minute == 0 -> if (meridiem.isEmpty() && hour in 1..12) "$h o'clock" else h
                english && minute < 10 -> "$m past $h"
                english -> "$h $m"
                minute == 0 -> h
                minute == 30 && language == "es" -> "$h y media"
                minute == 30 && language == "pt" -> "$h e meia"
                minute == 30 && language == "it" -> "$h e mezza"
                else -> "$h $and $m"
            }
            return if (meridiem.isEmpty()) result else "$result $meridiem"
        }
        var result = if (english) dotted.replace(text, "$1:$2") else hourMarker.replace(text, "$1:$2")
        if (':' !in result) return result
        result = duration.replace(result) {
            val (_, first, second, unit) = it.groupValues
            val offset = if (unit.startsWith("m", true)) 2 else 0
            buildList {
                if (first.toInt() != 0 || second.toInt() == 0) add(span(first.toInt(), offset))
                if (second.toInt() != 0) add(span(second.toInt(), offset + 2))
            }.joinToString(" $and ")
        }
        result = range.replace(result) {
            val (_, a, b, c, d) = it.groupValues
            val to = when (language) {
                "en" -> "to"
                "it" -> "alle"
                "pt" -> if (c.toInt() == 1) "à" else "às"
                else -> if (c.toInt() == 1) "a la" else "a las"
            }
            read(a.toInt(), b.toInt()) + " $to " + read(c.toInt(), d.toInt())
        }
        result = clock.replace(result) {
            val (_, hour, minute, meridiem) = it.groupValues
            if (meridiem.isNotEmpty() && hour.toInt() !in 1..12) it.value
            else read(hour.toInt(), minute.toInt(), meridiem)
        }
        return if (language == "it") italianOne.replace(result) {
            it.groupValues[1].dropLast(1) + "'una"
        } else result
    }

    private fun expandPolish(text: String, spell: (Long, String) -> String): String {
        if (':' !in text && '.' !in text) return text
        fun cardinal(value: Long) = spell(value, "%spellout-numbering")
        fun clockWords(hour: Long, minute: Long, context: String): String {
            val hourWords = if (hour == 0L && minute == 0L) {
                when (context) {
                    "o", "po", "od", "do" -> "północy"
                    "przed", "między" -> "północą"
                    else -> "północ"
                }
            } else {
                val rule = when (context) {
                    "o", "od", "do", "po" -> "%spellout-ordinal-feminine-genitive"
                    "przed", "między" -> "%spellout-ordinal-feminine-instrumental"
                    "na" -> "%spellout-ordinal-feminine-accusative"
                    else -> "%spellout-ordinal-feminine"
                }
                if (hour == 0L) cardinal(0) else spell(hour, rule)
            }
            return hourWords + if (minute == 0L) "" else " " + cardinal(minute)
        }
        fun measure(value: Long, unit: String): String {
            val words = requireNotNull(LocalizedUnits.words(unit, BigDecimal.valueOf(value), Locale.forLanguageTag("pl-PL")))
            return spell(value, "%spellout-cardinal-feminine") + " " + words
        }
        var result = polishRatio.replace(text) {
            val (_, cue, first, second) = it.groupValues
            "$cue ${cardinal(first.toLong())} do ${spell(second.toLong(), "%spellout-cardinal-masculine-genitive")}"
        }
        result = polishDuration.replace(result) {
            val (_, first, second, unit) = it.groupValues
            val a = first.toLong()
            val b = second.toLong()
            val hours = !unit.startsWith("min", true)
            buildList {
                if (a != 0L || b == 0L) add(measure(a, if (hours) "h" else "min"))
                if (b != 0L) add(measure(b, if (hours) "min" else "s"))
            }.joinToString(" i ")
        }
        result = polishRange.replace(result) {
            val (prefix, firstHour, firstMinute, connector, lastHour, lastMinute) = it.destructured
            if (connector.equals("a", true) && !prefix.equals("między", true)) return@replace it.value
            val between = prefix.equals("między", true)
            val from = prefix.ifEmpty { "od" }
            val to = if (between) "a" else "do"
            "$from ${clockWords(firstHour.toLong(), firstMinute.toLong(), from.lowercase())} $to " +
                clockWords(lastHour.toLong(), lastMinute.toLong(), if (between) "między" else "do")
        }
        return polishClock.replace(result) {
            val (prefix, marker, hour, separator, minute) = it.destructured
            if (separator == "." && prefix.isEmpty() && marker.isEmpty()) return@replace it.value
            val words = clockWords(hour.toLong(), minute.toLong(), prefix.lowercase())
            when {
                prefix.isNotEmpty() -> "$prefix $words"
                marker.isNotEmpty() -> "godzina $words"
                else -> words
            }
        }
    }
}
