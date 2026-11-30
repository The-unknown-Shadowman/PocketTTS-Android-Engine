package org.pockettts.android.engine

/** Unambiguous unit symbols in a German quantity. Symbols are case-sensitive. */
internal object GermanUnits {
    private data class UnitWords(
        val singular: String,
        val plural: String = singular,
        val feminine: Boolean = false
    )

    private val units = mapOf(
        "kg" to UnitWords("Kilogramm"),
        "g" to UnitWords("Gramm"),
        "mg" to UnitWords("Milligramm"),
        "µg" to UnitWords("Mikrogramm"),
        "μg" to UnitWords("Mikrogramm"),
        "t" to UnitWords("Tonne", "Tonnen", feminine = true),
        "km" to UnitWords("Kilometer"),
        "m" to UnitWords("Meter"),
        "cm" to UnitWords("Zentimeter"),
        "mm" to UnitWords("Millimeter"),
        "m²" to UnitWords("Quadratmeter"),
        "cm²" to UnitWords("Quadratzentimeter"),
        "m³" to UnitWords("Kubikmeter"),
        "cm³" to UnitWords("Kubikzentimeter"),
        "km/h" to UnitWords("Kilometer pro Stunde"),
        "m/s" to UnitWords("Meter pro Sekunde"),
        "kg/m³" to UnitWords("Kilogramm pro Kubikmeter"),
        "l" to UnitWords("Liter"),
        "L" to UnitWords("Liter"),
        "ml" to UnitWords("Milliliter"),
        "mL" to UnitWords("Milliliter"),
        "cl" to UnitWords("Zentiliter"),
        "s" to UnitWords("Sekunde", "Sekunden", feminine = true),
        "ms" to UnitWords("Millisekunde", "Millisekunden", feminine = true),
        "min" to UnitWords("Minute", "Minuten", feminine = true),
        "h" to UnitWords("Stunde", "Stunden", feminine = true),
        "°C" to UnitWords("Grad Celsius"),
        "°F" to UnitWords("Grad Fahrenheit"),
        "°" to UnitWords("Grad"),
        "%" to UnitWords("Prozent"),
        "‰" to UnitWords("Promille"),
        "€" to UnitWords("Euro"),
        "Hz" to UnitWords("Hertz"),
        "kHz" to UnitWords("Kilohertz"),
        "MHz" to UnitWords("Megahertz"),
        "GHz" to UnitWords("Gigahertz"),
        "W" to UnitWords("Watt"),
        "kW" to UnitWords("Kilowatt"),
        "Wh" to UnitWords("Wattstunde", "Wattstunden", feminine = true),
        "kWh" to UnitWords("Kilowattstunde", "Kilowattstunden", feminine = true),
        "V" to UnitWords("Volt"),
        "mV" to UnitWords("Millivolt"),
        "A" to UnitWords("Ampere"),
        "mA" to UnitWords("Milliampere"),
        "Pa" to UnitWords("Pascal"),
        "kPa" to UnitWords("Kilopascal"),
        "bar" to UnitWords("Bar"),
        "MB" to UnitWords("Megabyte"),
        "GB" to UnitWords("Gigabyte")
    )

    val pattern: String = units.keys.sortedByDescending { it.length }
        .joinToString("|") { Regex.escape(it) }

    fun spellOut(symbol: String, isOne: Boolean): String {
        val words = units.getValue(symbol)
        if (!isOne) return words.plural
        return (if (words.feminine) "eine " else "ein ") + words.singular
    }
}
