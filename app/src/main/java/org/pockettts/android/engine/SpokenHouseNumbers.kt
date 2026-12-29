package org.pockettts.android.engine

import java.util.Locale

/** Recognize a single-letter house suffix when a street name is next to it. */
internal object SpokenHouseNumbers {
    private val houseNumber = Regex("""([1-9][0-9]{0,5})\h*([A-Za-z])""")
    private const val nameWord = """(?:\p{Lu}[\p{L}\p{M}'’.-]*|[0-9]{1,3}(?i:st|nd|rd|th))"""
    private const val nameLink = """(?i:de|da|do|dos|das|del|della|delle|dei|degli|di|la|las|los|of|the)"""
    private const val englishType = """(?i:street|st|road|rd|avenue|ave|lane|ln|drive|dr|court|ct|place|pl|boulevard|blvd|terrace|ter|crescent|cres|way)\b"""
    private const val germanType = """(?i:straße|strasse|str|weg|platz|allee|gasse|ring|damm|ufer|chaussee|steig|pfad)\b"""
    private const val prefixedType = """(?i:calle|avenida|av|paseo|plaza|camino|ronda|carretera|via|viale|piazza|corso|vicolo|largo|strada|rua|travessa|praça|estrada|alameda|rodovia)\b"""
    private const val englishStreet = """(?:$nameWord\h+){1,5}$englishType"""
    private const val germanStreet = """(?:\p{Lu}[\p{L}\p{M}'’-]*|$nameWord\h+)$germanType"""
    private const val prefixedStreet = """$prefixedType\.?\h+(?:(?:$nameWord|$nameLink)\h+){0,5}$nameWord"""
    private const val street = """(?:$englishStreet|$germanStreet|$prefixedStreet)"""
    private val streetAfter = Regex("""\h*,?\h+$street(?![\p{L}\p{N}_])""")
    private val streetBefore = Regex("""\b$street(?:\.?\h*,\h*|\h+)$""")
    private val polishStreetBefore = Regex(
        """\b(?i:ulica|ul|aleja|al|plac|pl)\.?\h+(?:$nameWord\h+){0,4}$nameWord(?:\h*,\h*|\h+)$"""
    )

    fun find(token: String, text: String, range: IntRange, isPolish: Boolean = false): Pair<Long, String>? {
        val number = houseNumber.matchEntire(token) ?: return null
        val before = text.substring((range.first - 120).coerceAtLeast(0), range.first)
        // Punctuation attached to a token can mark the end of the sentence.
        val nextIsStreet = token.length == range.last - range.first + 1 &&
            streetAfter.matchesAt(text, range.last + 1)
        if (!nextIsStreet && !streetBefore.containsMatchIn(before) &&
            !(isPolish && polishStreetBefore.containsMatchIn(before))) return null
        return number.groupValues[1].toLong() to number.groupValues[2].uppercase(Locale.ROOT)
    }
}
