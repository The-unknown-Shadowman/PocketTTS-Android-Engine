package org.pockettts.android.engine

import java.util.Locale

private typealias SpeakPriceNumber = (String, Long, String, Boolean, Boolean) -> String

/** Use the pack's numeric grammar, including its decimal and thousands separators. */
internal class LocalizedPrices(private val language: String, private val number: Regex, private val amount: String) {
    private val connector = when (language) {
        "en" -> "to"
        "pt" -> "a|até"
        "pl" -> "do"
        else -> "a"
    }
    private val isPolish = language == "pl"
    private val currency = if (isPolish) """(?:$standardCurrency|(?iu:PLN|zł|złoty|złote|złotych))""" else standardCurrency
    private val currencyHint = Regex(currency)
    private val price by lazy(LazyThreadSafetyMode.NONE) {
        val pair = """($amount)(?:$gap([–—-]|\b(?:$connector)\b)$gap($amount))?"""
        Regex("""(?<![\p{L}\p{N}_.,:/+−@])(?:($currency)$gap$pair|$pair$gap($currency))""" +
            """(?:/(kg|kWh|l|h|km|m²))?(?![\p{L}\p{N}_/]|[.,][0-9])""")
    }

    fun expand(text: String, speak: SpeakPriceNumber): String {
        if (!currencyHint.containsMatchIn(text)) return text
        return price.replace(text) { match ->
            val g = match.groupValues
            // Prefix and suffix forms each capture the currency and a pair of amounts.
            val prefix = g[1].isNotEmpty()
            val token = if (prefix) g[1] else g[8]
            val currency = if (isPolish) token.uppercase(Locale.ROOT) else token
            val first = if (prefix) 2 else 5
            val second = g[first + 2]
            val spoken = if (isPolish) {
                val before = text.substring((match.range.first - 32).coerceAtLeast(0), match.range.first)
                val hasContext = polishPriceContext.containsMatchIn(before)
                val firstPrice = polishPrice(currency, g[first], hasContext || second.isNotEmpty(), speak)
                if (second.isEmpty()) firstPrice
                else (if (hasContext) "" else "od ") + firstPrice + " do " + polishPrice(currency, second, true, speak)
            } else renderPrice(currency, g[first], second, g[first + 1], speak)
            val index = perUnits.indexOf(g[9])
            if (index < 0) spoken else spoken + " " + when (language) {
                "en" -> listOf("per kilogram", "per kilowatt-hour", "per liter", "per hour", "per kilometer", "per square meter")
                "es" -> listOf("por kilogramo", "por kilovatio hora", "por litro", "por hora", "por kilómetro", "por metro cuadrado")
                "it" -> listOf("al chilogrammo", "per chilowattora", "al litro", "all'ora", "al chilometro", "al metro quadrato")
                "pl" -> listOf("za kilogram", "za kilowatogodzinę", "za litr", "za godzinę", "za kilometr", "za metr kwadratowy")
                else -> listOf("por quilograma", "por quilowatt-hora", "por litro", "por hora", "por quilómetro", "por metro quadrado")
            }[index]
        }
    }

    private fun renderPrice(currency: String, first: String, second: String, connector: String, speak: SpeakPriceNumber): String {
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
            if (fraction.length > 2) return speak(sign, major, fraction, false, false) + " " + units[1]
            val minor = fraction.padEnd(2, '0').toLong()
            return buildList {
                if (major != 0L || minor == 0L) {
                    add(speak(sign, major, "", feminine, false) + " " + units[if (major == 1L) 0 else 1])
                }
                if (minor != 0L) {
                    add(speak(if (major == 0L) sign else "", minor, "", false, false) + " " + units[if (minor == 1L) 2 else 3])
                }
            }.joinToString(" $and ")
        }
        val to = when (language) {
            "en" -> "to"
            "pt" -> if (connector == "a") "a" else "até"
            else -> "a"
        }
        return render(first) + if (second.isEmpty()) "" else " $to " + render(second)
    }

    private fun polishPrice(
        currency: String, raw: String, genitive: Boolean, speak: SpeakPriceNumber
    ): String {
        val (_, sign, whole, fraction) = number.matchEntire(raw)!!.groupValues
        val major = whole.filter(Char::isDigit).toLong()
        val (units, cents) = when (currency) {
            "PLN", "ZŁ", "ZŁOTY", "ZŁOTE", "ZŁOTYCH" -> zlotys to groszy
            "$", "USD" -> dollars to centsUS
            "£", "GBP" -> pounds to pence
            "R$", "BRL" -> reais to centavos
            else -> euros to centsUS
        }
        if (fraction.length > 2) return speak(sign, major, fraction, false, genitive) + " " + units.genitiveOne
        val minor = fraction.padEnd(2, '0').toLong()
        return buildList {
            if (major != 0L || minor == 0L) add(speak(sign, major, "", false, genitive) + " " + units.form(major, genitive))
            if (minor != 0L) add(speak(if (major == 0L) sign else "", minor, "", false, genitive) + " " + cents.form(minor, genitive))
        }.joinToString(" i ")
    }

    private data class PolishForms(val one: String, val few: String, val many: String, val genitiveOne: String) {
        fun form(n: Long, genitive: Boolean) = when {
            genitive -> if (n == 1L) genitiveOne else many
            n == 1L -> one
            n % 10 in 2L..4L && n % 100 !in 12L..14L -> few
            else -> many
        }
    }

    private companion object {
        const val gap = """[ \t\u00a0\u202f]*"""
        const val standardCurrency = """(?:€|EUR|[Ee]uros?|USD|R\$|BRL|\$|£|GBP)"""
        val polishPriceContext = Regex("""(?iu)\b(?:od|do)\h+$""")
        val perUnits = listOf("kg", "kWh", "l", "h", "km", "m²")
        val zlotys = PolishForms("złoty", "złote", "złotych", "złotego")
        val groszy = PolishForms("grosz", "grosze", "groszy", "grosza")
        val dollars = PolishForms("dolar", "dolary", "dolarów", "dolara")
        val centsUS = PolishForms("cent", "centy", "centów", "centa")
        val pounds = PolishForms("funt", "funty", "funtów", "funta")
        val pence = PolishForms("pens", "pensy", "pensów", "pensa")
        val reais = PolishForms("real", "reale", "reali", "reala")
        val centavos = PolishForms("centavo", "centavo", "centavo", "centavo")
        val euros = PolishForms("euro", "euro", "euro", "euro")
    }
}
