package org.pockettts.android.engine

/** Use the pack's numeric grammar, including its decimal and thousands separators. */
internal class LocalizedPrices(private val language: String, private val number: Regex, private val amount: String) {
    private val connector = when (language) {
        "en" -> "to"
        "pt" -> "a|até"
        else -> "a"
    }
    private val price by lazy(LazyThreadSafetyMode.NONE) {
        val pair = """($amount)(?:$gap([–—-]|\b(?:$connector)\b)$gap($amount))?"""
        Regex("""(?<![\p{L}\p{N}_.,:/+−@])(?:($currency)$gap$pair|$pair$gap($currency))""" +
            """(?:/(kg|kWh|l|h|km|m²))?(?![\p{L}\p{N}_/]|[.,][0-9])""")
    }

    fun expand(text: String, speak: (String, Long, String, Boolean) -> String): String {
        if (!currencyHint.containsMatchIn(text)) return text
        return price.replace(text) { match ->
            val g = match.groupValues
            // Prefix and suffix forms each capture the currency and a pair of amounts.
            val prefix = g[1].isNotEmpty()
            val currency = if (prefix) g[1] else g[8]
            val first = if (prefix) 2 else 5
            val units = when (currency) {
                "$", "USD" -> when (language) {
                    "en" -> listOf("dollar", "dollars", "cent", "cents")
                    "it" -> listOf("dollaro", "dollari", "centesimo", "centesimi")
                    else -> listOf("dólar", "dólares", "centavo", "centavos")
                }
                "£", "GBP" -> when (language) {
                    "en" -> listOf("pound", "pounds", "penny", "pence")
                    "it" -> listOf("sterlina", "sterline", "penny", "pence")
                    else -> listOf("libra", "libras", "penny", "pence")
                }
                "R$", "BRL" -> listOf("real", "reais", "centavo", "centavos")
                else -> when (language) {
                    "en" -> listOf("euro", "euros", "cent", "cents")
                    "it" -> listOf("euro", "euro", "centesimo", "centesimi")
                    "es" -> listOf("euro", "euros", "céntimo", "céntimos")
                    else -> listOf("euro", "euros", "cêntimo", "cêntimos")
                }
            }
            val and = when (language) { "en" -> "and"; "es" -> "con"; else -> "e" }
            fun render(raw: String): String {
                val (_, sign, whole, fraction) = number.matchEntire(raw)!!.groupValues
                val major = whole.filter(Char::isDigit).toLong()
                val feminine = currency == "£" || currency == "GBP"
                if (fraction.length > 2) return speak(sign, major, fraction, false) + " " + units[1]
                val minor = fraction.padEnd(2, '0').toLong()
                return buildList {
                    if (major != 0L || minor == 0L) {
                        add(speak(sign, major, "", feminine) + " " + units[if (major == 1L) 0 else 1])
                    }
                    if (minor != 0L) {
                        add(speak(if (major == 0L) sign else "", minor, "", false) + " " + units[if (minor == 1L) 2 else 3])
                    }
                }.joinToString(" $and ")
            }
            val second = g[first + 2]
            val to = when (language) {
                "en" -> "to"
                "pt" -> if (g[first + 1] == "a") "a" else "até"
                else -> "a"
            }
            val spoken = render(g[first]) + if (second.isEmpty()) "" else " $to " + render(second)
            val index = perUnits.indexOf(g[9])
            if (index < 0) spoken else spoken + " " + when (language) {
                "en" -> listOf("per kilogram", "per kilowatt-hour", "per liter", "per hour", "per kilometer", "per square meter")
                "es" -> listOf("por kilogramo", "por kilovatio hora", "por litro", "por hora", "por kilómetro", "por metro cuadrado")
                "it" -> listOf("al chilogrammo", "per chilowattora", "al litro", "all'ora", "al chilometro", "al metro quadrato")
                else -> listOf("por quilograma", "por quilowatt-hora", "por litro", "por hora", "por quilómetro", "por metro quadrado")
            }[index]
        }
    }

    private companion object {
        const val gap = """[ \t\u00a0\u202f]*"""
        const val currency = """(?:€|EUR|[Ee]uros?|USD|R\$|BRL|\$|£|GBP)"""
        val currencyHint = Regex(currency)
        val perUnits = listOf("kg", "kWh", "l", "h", "km", "m²")
    }
}
