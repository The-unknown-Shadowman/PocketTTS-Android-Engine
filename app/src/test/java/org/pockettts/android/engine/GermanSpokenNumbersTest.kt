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
        assertEquals("fünfhunderttausend Euro fünfundzwanzig Cent.", spoken("500.000,25 Euro."))
    }

    @Test fun nonNumericIdentifiersAndMalformedValuesStayIntact() {
        val text = "Version 1.2.2026, 192.168.1.43, 3:120, 23/11/2026, v2026, 0007, 12,34,56, " +
            "file-500000.wav, https://example.com/500000, person@example.com, 3–5"
        assertEquals(text, spoken(text))
    }

    @Test fun germanQuantitiesSpeakUnitsWithOrWithoutASpace() {
        assertEquals("zwei Komma fünf Kilogramm kosten zwölf Euro.", spoken("2,5 kg kosten 12€."))
        assertEquals("ein Kilogramm, eine Minute, zwei Minuten und fünf Milliliter.",
            spoken("1kg, 1 min, 2 min und 5\u202fml."))
        assertEquals("minus zwölf Grad Celsius, achtzig Kilometer pro Stunde und zehn Prozent.",
            spoken("−12°C, 80 km/h und 10 %."))
        assertEquals("drei Quadratmeter, vier Kubikmeter und eine Kilowattstunde.",
            spoken("3 m², 4 m³ und 1 kWh."))
    }

    @Test fun unitSymbolsRespectTokenBoundariesAndCapitalization() {
        val text = "v2kg PK5kg 5kg.zip 3 m/sensor https://example.com/5kg 5ML 5Kg"
        assertEquals("v2kg PK5kg 5kg.zip drei m/sensor https://example.com/5kg 5ML 5Kg", spoken(text))
        assertEquals("2,5 kg", SpokenNumbers.normalize("2,5 kg", Locale.US))
    }
}
