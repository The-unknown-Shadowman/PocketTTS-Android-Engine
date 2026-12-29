package org.pockettts.android.engine

import java.util.Locale

/** Prepare numbers for the selected model's language before tokenization. */
internal object SpokenNumbers {
    fun normalize(text: String, locale: Locale): String {
        // Use the selected model's language, never the phone's display language.
        if (text.none { it in '0'..'9' }) return text
        return when (locale.language) {
            "de" -> GermanSpokenNumbers.normalize(text)
            "en", "es", "it", "pt", "pl" -> LocalizedSpokenNumbers(locale).normalize(text)
            else -> text
        }
    }

    private val germanSmall = listOf("", "eins", "zwei", "drei", "vier", "fünf", "sechs", "sieben", "acht", "neun",
        "zehn", "elf", "zwölf", "dreizehn", "vierzehn", "fünfzehn", "sechzehn", "siebzehn", "achtzehn", "neunzehn")
    private val germanTens = listOf("", "", "zwanzig", "dreißig", "vierzig", "fünfzig", "sechzig", "siebzig", "achtzig", "neunzig")

    private fun germanSmall(number: Int): String = when {
        number < 20 -> germanSmall[number]
        number < 100 -> (if (number % 10 == 0) "" else
            (if (number % 10 == 1) "ein" else germanSmall[number % 10]) + "und") + germanTens[number / 10]
        else -> (if (number / 100 == 1) "ein" else germanSmall[number / 100]) + "hundert" +
            germanSmall(number % 100)
    }

    internal fun german(number: Long): String {
        if (number == 0L) return "null"
        var remaining = number
        val parts = mutableListOf<String>()
        for ((scale, name) in listOf(1_000_000_000_000L to "Billion", 1_000_000_000L to "Milliarde",
            1_000_000L to "Million")) {
            val count = (remaining / scale).toInt()
            if (count > 0) parts += if (count == 1) "eine $name" else germanSmall(count) + " " +
                name + (if (name == "Milliarde") "n" else "en")
            remaining %= scale
        }
        val thousands = (remaining / 1000).toInt()
        val tail = (if (thousands == 0) "" else
            (if (thousands == 1) "ein" else germanSmall(thousands)) + "tausend") +
            germanSmall((remaining % 1000).toInt())
        if (tail.isNotEmpty()) parts += tail
        return parts.joinToString(" ")
    }
}
