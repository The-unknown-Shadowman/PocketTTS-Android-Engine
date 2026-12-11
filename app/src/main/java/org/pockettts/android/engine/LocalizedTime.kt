package org.pockettts.android.engine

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

    fun expand(text: String, language: String, spell: (Long, String) -> String): String {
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
}
