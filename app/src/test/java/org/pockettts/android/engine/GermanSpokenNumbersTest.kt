package org.pockettts.android.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class GermanSpokenNumbersTest {
    private fun spoken(text: String) = SpokenNumbers.normalize(text, Locale.GERMANY)

    @Test fun germanDatesUseMonthNamesAndDeclineTheDay() {
        assertEquals("Am ersten Mai zweitausendsechsundzwanzig beginnt der Kurs.",
            spoken("Am 01.05.2026 beginnt der Kurs."))
        assertEquals("Der vierundzwanzigste Dezember zweitausendsechsundzwanzig.",
            spoken("Der 2026-12-24."))
        assertEquals("Seit dem dritten Oktober neunzehnhundertneunzig.",
            spoken("Seit dem 3. Oktober 1990."))
        assertEquals("Am fünften Dezember bleibt es ruhig.", spoken("Am 5.12. bleibt es ruhig."))
        assertEquals("Termin am fünften Dezember", spoken("Termin am 5.12"))
        assertEquals("Am neunundzwanzigsten Februar zweitausendvierundzwanzig.",
            spoken("Am 29.02.2024."))
        assertEquals("Am 29.02.2026 und am 31. Februar 2026.", spoken("Am 29.02.2026 und am 31. Februar 2026."))
    }

    @Test fun enumerationsAndOrdinalsDoNotBecomeSentenceBreaks() {
        assertEquals("erstens, öffnen\n  zweitens, prüfen\ndrittens, speichern",
            spoken("1. öffnen\n  2) prüfen\n3. speichern"))
        assertEquals("der erste Schritt, die zweite Runde und zum dritten Mal",
            spoken("der 1. Schritt, die 2. Runde und zum 3. Mal"))
        assertEquals("dritter Platz. Im einundzwanzigsten Jahrhundert.", spoken("3. Platz. Im 21. Jahrhundert."))
        assertEquals("Ich habe drei. Danach gehe ich.", spoken("Ich habe 3. Danach gehe ich."))
        assertEquals("zweitens.", spoken("2."))
        assertEquals("Schritte: erstens, öffnen", spoken("Schritte: 1. öffnen"))
    }

    @Test fun smallNumbersAndGermanDecimalsAreExpandedWithoutRounding() {
        assertEquals("null, sieben, vierundsechzig und einhundertfünfundzwanzig.",
            spoken("0, 7, 64 und 125."))
        assertEquals("minus zwölf Komma null fünf Grad und plus drei.",
            spoken("−12,05 Grad und +3."))
        assertEquals("fünfhunderttausend Komma zwei fünf Euro.", spoken("500.000,25 Euro."))
    }

    @Test fun nonNumericIdentifiersAndMalformedValuesStayIntact() {
        val text = "Version 1.2.2026, 192.168.1.43, 3:120, 23/11/2026, v2026, 0007, 12,34,56, " +
            "file-500000.wav, https://example.com/500000, person@example.com, 3–5"
        assertEquals(text, spoken(text))
    }
}
