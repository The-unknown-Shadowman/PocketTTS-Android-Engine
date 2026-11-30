package org.pockettts.android.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class SpokenNumbersTest {
    private fun spoken(text: String, tag: String = "en-US") =
        SpokenNumbers.normalize(text, Locale.forLanguageTag(tag))

    @Test fun englishCardinalsAndDecimalsKeepTheirValue() {
        assertEquals("There were five hundred thousand men and one million two hundred thirty-four thousand five hundred sixty-seven people.",
            spoken("There were 500,000 men and 1,234,567 people."))
        assertEquals("zero, seven and one hundred twenty-five.", spoken("0, 7 and 125."))
        assertEquals("minus twelve point zero five", spoken("−12.05"))
        assertEquals("one billion", spoken("1,000,000,000"))
        assertEquals("nine hundred ninety-nine trillion nine hundred ninety-nine billion " +
            "nine hundred ninety-nine million nine hundred ninety-nine thousand nine hundred ninety-nine",
            spoken("999999999999999"))
    }

    @Test fun englishDatesFollowTheModelRegion() {
        assertEquals("On May first, two thousand twenty-six.", spoken("On 05/01/2026."))
        assertEquals("On the fifth of January two thousand twenty-six.", spoken("On 05/01/2026.", "en-GB"))
        assertEquals("On May first, two thousand twenty-six.", spoken("On 2026-05-01."))
        assertEquals("On the first of May two thousand twenty-six.", spoken("On the 1st of May 2026.", "en-GB"))
        assertEquals("On February twenty-ninth, two thousand twenty-four.", spoken("On February 29, 2024."))
        assertEquals("On February 29, 2026.", spoken("On February 29, 2026."))
    }

    @Test fun ordinalsAndNumberedListsSpeakWithoutAnExtraSentenceBreak() {
        assertEquals("the first step, the second round and the twenty-third entry", spoken("the 1st step, the 2nd round and the 23rd entry"))
        assertEquals("first, Open\n  second, Check\nthird, Save", spoken("1. Open\n  2) Check\n3. Save"))
        assertEquals("I have three. Then I leave.", spoken("I have 3. Then I leave."))
        assertEquals("primer puesto, segunda ronda, tercer intento", spoken("1.er puesto, 2.ª ronda, 3.er intento", "es-ES"))
        assertEquals("El primero lleva dos coma cinco kilogramos.", spoken("El 1.º lleva 2,5 kg.", "es-ES"))
        assertEquals("prima fase", spoken("1ª fase", "it-IT"))
        assertEquals("primeiro, Abrir\nsegundo, Guardar", spoken("1. Abrir\n2) Guardar", "pt-PT"))
    }

    @Test fun romanceDatesAndDecimalsUseLocalWords() {
        assertEquals("El primero de mayo de dos mil veintiséis.", spoken("El 01/05/2026.", "es-ES"))
        assertEquals("Il primo maggio duemilaventisei.", spoken("Il 1 maggio 2026.", "it-IT"))
        assertEquals("Em primeiro de maio de dois mil e vinte e seis.", spoken("Em 2026-05-01.", "pt-PT"))
        assertEquals("doce coma cero cinco", spoken("12,05", "es-ES"))
        assertEquals("dodici virgola zero cinque", spoken("12,05", "it-IT"))
        assertEquals("doze vírgula zero cinco", spoken("12,05", "pt-PT"))
    }

    @Test fun quantitiesUseTheLocalizedUnitAndPluralForm() {
        assertEquals("one kilogram, two kilograms, twenty degrees Celsius and eighty kilometers per hour.",
            spoken("1kg, 2 kg, 20°C and 80 km/h."))
        assertEquals("dos coma cinco kilogramos, una hora y dos horas", spoken("2,5 kg, 1 h y 2 h", "es-ES"))
        assertEquals("due chilogrammi, una volta, venti gradi Celsius", spoken("2 kg, una volta, 20°C", "it-IT"))
        assertEquals("dois quilogramas, uma hora, vinte graus Celsius e vinte por cento",
            spoken("2 kg, 1 h, 20°C e 20%", "pt-PT"))
    }

    @Test fun identifiersAndMalformedNumericExpressionsArePreserved() {
        val text = "000500 abc500000 500000.wav 3:500000 500000:3 1.2.3 192.168.1.43 " +
            "1,23,456 1000000000000000 .500000 v2kg 5kg.zip 3–5 https://example.com/500000 version 1/5/2026"
        assertEquals(text, spoken(text))
        assertEquals("31/02/2026, 12nd and 5Kg", spoken("31/02/2026, 12nd and 5Kg"))
        assertEquals("Versión 1.2.2026", spoken("Versión 1.2.2026", "es-ES"))
        assertEquals("500,000", spoken("500,000", "fr-FR"))
        assertEquals("Five hundred thousand.", spoken("Five hundred thousand."))
    }
}
