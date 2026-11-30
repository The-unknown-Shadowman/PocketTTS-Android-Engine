package org.pockettts.android.engine

import com.ibm.icu.number.NumberFormatter
import com.ibm.icu.number.Precision
import com.ibm.icu.text.ConstrainedFieldPosition
import com.ibm.icu.text.NumberFormat
import com.ibm.icu.util.Currency
import com.ibm.icu.util.MeasureUnit
import java.math.BigDecimal
import java.util.Locale

internal object LocalizedUnits {
    private val bySymbol = buildMap {
        put("kg", MeasureUnit.KILOGRAM)
        put("g", MeasureUnit.GRAM)
        put("mg", MeasureUnit.MILLIGRAM)
        put("µg", MeasureUnit.MICROGRAM)
        put("μg", MeasureUnit.MICROGRAM)
        put("t", MeasureUnit.TONNE)
        put("km", MeasureUnit.KILOMETER)
        put("m", MeasureUnit.METER)
        put("cm", MeasureUnit.CENTIMETER)
        put("mm", MeasureUnit.MILLIMETER)
        put("m²", MeasureUnit.SQUARE_METER)
        put("cm²", MeasureUnit.SQUARE_CENTIMETER)
        put("m³", MeasureUnit.CUBIC_METER)
        put("cm³", MeasureUnit.CUBIC_CENTIMETER)
        put("km/h", MeasureUnit.KILOMETER_PER_HOUR)
        put("m/s", MeasureUnit.METER_PER_SECOND)
        put("kg/m³", MeasureUnit.forIdentifier("kilogram-per-cubic-meter"))
        put("l", MeasureUnit.LITER)
        put("L", MeasureUnit.LITER)
        put("ml", MeasureUnit.MILLILITER)
        put("mL", MeasureUnit.MILLILITER)
        put("cl", MeasureUnit.CENTILITER)
        put("s", MeasureUnit.SECOND)
        put("ms", MeasureUnit.MILLISECOND)
        put("min", MeasureUnit.MINUTE)
        put("h", MeasureUnit.HOUR)
        put("°C", MeasureUnit.CELSIUS)
        put("°F", MeasureUnit.FAHRENHEIT)
        put("°", MeasureUnit.DEGREE)
        put("%", MeasureUnit.PERCENT)
        put("‰", MeasureUnit.PERMILLE)
        put("€", Currency.getInstance("EUR"))
        put("Hz", MeasureUnit.HERTZ)
        put("kHz", MeasureUnit.KILOHERTZ)
        put("MHz", MeasureUnit.MEGAHERTZ)
        put("GHz", MeasureUnit.GIGAHERTZ)
        put("W", MeasureUnit.WATT)
        put("kW", MeasureUnit.KILOWATT)
        put("Wh", MeasureUnit.forIdentifier("watt-hour"))
        put("kWh", MeasureUnit.KILOWATT_HOUR)
        put("V", MeasureUnit.VOLT)
        put("mV", MeasureUnit.VOLT.withPrefix(MeasureUnit.MeasurePrefix.MILLI))
        put("A", MeasureUnit.AMPERE)
        put("mA", MeasureUnit.MILLIAMPERE)
        put("Pa", MeasureUnit.PASCAL)
        put("kPa", MeasureUnit.PASCAL.withPrefix(MeasureUnit.MeasurePrefix.KILO))
        put("bar", MeasureUnit.BAR)
        put("MB", MeasureUnit.MEGABYTE)
        put("GB", MeasureUnit.GIGABYTE)
    }

    val pattern = bySymbol.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }

    fun words(symbol: String, value: BigDecimal, locale: Locale): String? {
        val formatted = NumberFormatter.withLocale(locale)
            .unit(bySymbol.getValue(symbol))
            .unitWidth(NumberFormatter.UnitWidth.FULL_NAME)
            .precision(Precision.unlimited())
            .format(value)
        val field = ConstrainedFieldPosition()
        while (formatted.nextPosition(field)) {
            when (field.field) {
                NumberFormat.Field.MEASURE_UNIT, NumberFormat.Field.CURRENCY,
                NumberFormat.Field.PERCENT, NumberFormat.Field.PERMILLE ->
                    return formatted.subSequence(field.start, field.limit).toString()
            }
        }
        return null
    }
}
