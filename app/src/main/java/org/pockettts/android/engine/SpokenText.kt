package org.pockettts.android.engine

import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Prepares text only for synthesis. Screen text and installed voice data stay intact. */
internal object SpokenText {
    private val languages = listOf("de", "en", "es", "it", "pt", "pl")
    private val dictionaries = ConcurrentHashMap<String, Dictionary>()
    private val protected = Regex("""(?:https?://|www\.|mailto:)\S+|[\w.+-]+@[\w.-]+\.[a-z]{2,}""", RegexOption.IGNORE_CASE)

    private val bullet = Regex(
        """(?m)^[ \t\u00a0]*(?![-*_](?:[ \t]*[-*_]){2,}[ \t]*$)""" +
            """(?:[-+*–—][ \t\u00a0]+|[•◦▪▫‣●○][ \t\u00a0]*)(?:\[[ xX]\][ \t\u00a0]+)?(?=\S)"""
    )

    private val singleWord = Regex("""\p{L}+""")
    private val dashAside = Regex("""[ \t]+[–—][ \t]+""")
    private val compactNouns = Regex("""\p{Lu}\p{Ll}+(?:[ \t]+[-–—][ \t]+\p{Lu}\p{Ll}+){2,7}\.?""")
    private val compactWords = Regex("""\p{L}{2,}(?:[ \t]+[-–—][ \t]+\p{L}{2,}){2,7}\.?""")
    private val spanishI = Regex("""(?i)^h?i(?![aeou])""")
    private val nounBreak = Regex("""[ \t]+[-–—][ \t]+""")
    private val leadingDash = Regex("""^[-–—][ \t]+(?=\S)""")
    private val introDash = Regex("""(?<=[:.!?])[ \t]+[-–—][ \t]+(?=\S)""")
    private val numericRange = Regex("""[0-9][ \t]+[-–—][ \t]+[0-9]""")
    private val inlineBullet = Regex("""[ \t]+•[ \t]*""")

    // A client may have folded all list lines into a single string.
    private fun restoreDashList(text: String, language: String): String {
        if (language !in languages || '\n' in text || '\r' in text || !nounBreak.containsMatchIn(text)) return text
        val line = text.trim()
        if (numericRange.containsMatchIn(line)) return text
        val compact = if (language == "de") compactNouns else compactWords
        if (compact.matches(line)) return "• " + nounBreak.replace(line, "\n• ")
        val marker = leadingDash.find(line) ?: introDash.find(line) ?: return text
        val body = line.substring(marker.range.last + 1)
        if (!nounBreak.containsMatchIn(body) || body.none(Char::isLetter)) return text
        return line.take(marker.range.first) + "\n• " + nounBreak.replace(body, "\n• ")
    }

    /** Use one utterance for short word lists, preserving sentence breaks for longer entries. */
    fun synthesisParts(text: String, locale: Locale): List<String> {
        val language = locale.language
        val lines = if (text.count { it == '•' } > 1) inlineBullet.replace(text, "\n• ")
            else restoreDashList(text, language)
        if (!bullet.containsMatchIn(lines)) return listOf(normalize(lines, locale))
        val parts = bullet.split(lines)
        val intro = normalize(parts.first().trim(), locale).trimEnd(',', ';', ':').trimEnd()
        val items = parts.drop(1).map { normalize(it.trim(), locale).trimEnd(',', ';', ':').trimEnd() }
            .filter { it.isNotBlank() }
        val words = items.map { it.removeSuffix(".") }
        val body = if (language in languages && words.size in 2..8 && words.all(singleWord::matches)) {
            val conjunction = when (language) {
                "de" -> "und"
                "en" -> "and"
                "es" -> if (spanishI.containsMatchIn(words.last())) "e" else "y"
                "pl" -> "i"
                else -> "e"
            }
            listOf(words.dropLast(1).joinToString(", ") + " $conjunction " + words.last())
        } else items
        return (listOf(intro) + body).filter(String::isNotBlank).map {
            if (it.last() in ".!?") it else "$it."
        }
    }

    fun normalize(text: String, locale: Locale): String {
        val lang = locale.language
        if (lang !in languages || text.isBlank()) return text
        val dict = dictionaries.computeIfAbsent(lang) { Dictionary(it) }
        val out = StringBuilder()
        var pos = 0
        for (match in protected.findAll(text)) {
            out.append(dict.expand(text.substring(pos, match.range.first), locale))
            out.append(match.value)
            pos = match.range.last + 1
        }
        return out.append(dict.expand(text.substring(pos), locale)).toString().trim()
    }

    private class Dictionary(private val language: String) {
        private val index = languages.indexOf(language)
        private val bible by lazy { BibleReferences(language) }
        private val symbols = buildMap {
            for (row in symbolsTable.trim().lines()) {
                val fields = row.split('|')
                for (symbol in fields.first().split(' ')) put(symbol, fields[index + 1])
            }
        }
        private val pattern = Regex(symbols.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) })
        private val abbreviations = when (language) {
            "de" -> mapOf("z.B." to "zum Beispiel", "d.h." to "das heißt", "u.a." to "unter anderem",
                "i.d.R." to "in der Regel", "ggf." to "gegebenenfalls", "bzw." to "beziehungsweise",
                "vgl." to "vergleiche", "ca." to "circa", "Nr." to "Nummer", "inkl." to "inklusive",
                "zzgl." to "zuzüglich", "MwSt." to "Mehrwertsteuer", "usw." to "und so weiter")
            "en" -> mapOf("e.g." to "for example", "i.e." to "that is", "etc." to "and so on", "cf." to "compare")
            "es" -> mapOf("p.ej." to "por ejemplo", "pág." to "página", "etc." to "etcétera")
            "it" -> mapOf("ad es." to "ad esempio", "ecc." to "eccetera", "cfr." to "confronta")
            "pl" -> mapOf("np." to "na przykład", "tj." to "to jest", "tzn." to "to znaczy",
                "m.in." to "między innymi", "itd." to "i tak dalej", "itp." to "i tym podobne",
                "ok." to "około", "św." to "święty", "ww." to "wersety",
                "ul." to "ulica", "al." to "aleja", "pl." to "plac")
            else -> mapOf("p.ex." to "por exemplo", "pág." to "página", "etc." to "e assim por diante")
        }.mapKeys { it.key.lowercase() }
        private val abbreviation = Regex(abbreviations.keys.joinToString("|", """(?<![\p{L}\p{N}_./@])(?:""",
            """)(?![\p{L}\p{N}_./@])""") { key ->
            key.dropLast(1).split('.').joinToString("""\.[ \t]*""") { Regex.escape(it) } + """\."""
        }, RegexOption.IGNORE_CASE)
        private val verse = listOf("Vers", "verse", "versículo", "versetto", "versículo", "werset")[index]
        private val times = listOf("mal", "times", "por", "per", "vezes", "razy")[index]
        private val next = listOf("dann", "then", "luego", "poi", "depois", "następnie")[index]
        private val plus = listOf("plus", "plus", "más", "più", "mais", "plus")[index]
        private val minus = listOf("minus", "minus", "menos", "meno", "menos", "minus")[index]

        fun expand(input: String, locale: Locale): String {
            if (input.isBlank()) return input
            var value = input.replace("\ufe0f", "").replace("\ufe0e", "")
            if (value.any { it.isDigit() } && (value.any { it == ':' || it == ',' } || shortPsalm.containsMatchIn(value)))
                value = bible.expand(value)
            if (language == "en") {
                value = englishVerse.replace(value) { if (it.groupValues[1].length > 1) "verses " else "verse " }
            }
            value = superscript.replace(value) { match ->
                val digits = match.value.map { upperDigits.indexOf(it) }.joinToString("")
                if (language == "de") "Der " + GermanSpokenNumbers.ordinalStem(digits.toLong()) + "e Vers, "
                else "$verse $digits, "
            }
            if ('.' in value) value = abbreviation.replace(value) {
                abbreviations.getValue(it.value.lowercase().replace(dotSpace, "."))
            }
            if (language == "pl") {
                value = polishHalf.replace(value, "$1,5")
                value = polishNumberLabel.replace(value, "numer")
                value = chemistry.replace(value) { if (it.value == "CO₂") "dwutlenek węgla" else "woda" }
                value = polishYearMarker.replace(value) {
                    if (it.range.last == value.lastIndex || sentenceAfterYear.matchesAt(value, it.range.last + 1)) "roku."
                    else "roku"
                }
                value = value.replace("℃", " °C").replace("℉", " °F")
                value = value.replace("†", " krzyż ").replace("‡", " podwójny krzyż ")
                value = polishMenu.replace(value) { it.groupValues[1] + ", " + next + " " }
            }
            if (language == "de") {
                value = mixedHalf.replace(value) { it.groupValues[1] + ",5 " }
                value = chemistry.replace(value) { if (it.value == "CO₂") "Kohlendioxid" else "Wasser" }
                value = value.replace("℃", " °C").replace("℉", " °F")
                value = value.replace("″", " Zoll")
                value = verseShort.replace(value, "Vers ")
                value = value.replace("†", " Kreuz ").replace("‡", " Doppelkreuz ")
                value = ratio.replace(value) { it.groupValues[1] + " " + it.groupValues[2] + " zu " + it.groupValues[3] }
                if ("Uhr" in value && '.' in value) {
                    value = dottedTime.replace(value) { it.value.replace('.', ':') }
                }
                value = duration.replace(value) { match ->
                    val minutes = match.groupValues[3].startsWith("m", ignoreCase = true)
                    val first = match.groupValues[1].toInt()
                    val second = match.groupValues[2].toInt()
                    buildList {
                        if (first != 0 || second == 0) add(first.toString() + if (minutes) " min" else " h")
                        if (second != 0) add(second.toString() + if (minutes) " s" else " min")
                    }.joinToString(" und ")
                }
                value = clockRange.replace(value) { it.groupValues[1] + " bis " }
                value = clock.replace(value) {
                    val hour = it.groupValues[1].toInt()
                    val minute = it.groupValues[2].toInt()
                    if (hour > 23 || minute > 59) it.value else {
                        val h = if (hour == 1) "ein" else SpokenNumbers.german(hour.toLong())
                        h + " Uhr" + if (minute == 0) "" else " " + SpokenNumbers.german(minute.toLong())
                    }
                }
            }
            value = dimensions.replace(value) { it.groupValues[1] + " $times " }
            value = add.replace(value, " $plus ")
            value = subtract.replace(value, " $minus ")
            value = menu.replace(value) { it.groupValues[1] + ", " + next + " " }
            value = pattern.replace(value) { match ->
                val word = symbols.getValue(match.value)
                val before = value.substring(maxOf(0, match.range.first - word.length - 3), match.range.first).trimEnd()
                val after = value.substring(match.range.last + 1, minOf(value.length, match.range.last + word.length + 4)).trimStart()
                if (match.value.first().code > 0x2000 &&
                    (before.equals(word, true) || before.endsWith(" $word", true) ||
                    after.equals(word, true) || after.startsWith("$word ", true))) " " else " $word "
            }
            // Keep the colon through number expansion so headings can still introduce lists.
            value = SpokenNumbers.normalize(value, locale)
            if (language == "pl") {
                value = polishStandaloneSymbol.replace(value) { " " + polishSymbolNames.getValue(it.value) + " " }
            }
            value = dashAside.replace(value, ", ")
            value = proseColon.replace(value, ",")
            value = semicolon.replace(value, ", ")
            value = value.replace('„',' ').replace('“',' ').replace('”',' ').replace('«',' ').replace('»',' ')
            if (language == "pl") value = value.replace('"', ' ')
            value = repeatedSpaces.replace(value, " ").replace(beforeMark, "$1")
            if (!input.first().isWhitespace()) value = value.trimStart()
            if (!input.last().isWhitespace()) value = value.trimEnd()
            return value
        }
    }

    private const val upperDigits = "⁰¹²³⁴⁵⁶⁷⁸⁹"
    private val superscript = Regex("""(?<!\S)[¹²³⁴⁵⁶⁷⁸⁹][$upperDigits]{0,2}(?=[ \t]*[\p{Lu}„“])""")
    private val dotSpace = Regex("""\.[ \t]+""")
    private val repeatedSpaces = Regex(" {2,}")
    private val beforeMark = Regex("""[ \t]+([.,!?])""")
    private val dimensions = Regex("""(?<![\p{L}\p{N}_./])([1-9][0-9]{0,5})[ \t]*[xX*][ \t]*(?=[0-9]{1,6}(?![\p{L}\p{N}_]))""")
    private val add = Regex("""(?<=[0-9])[ \t]*\+[ \t]*(?=[0-9])""")
    private val subtract = Regex("""(?<=[0-9])[ \t]*(?:−(?=[ \t]*[0-9])|-(?=[ \t]*[0-9]+[ \t]*=))[ \t]*""")
    private val menu = Regex("""(?i)\b(Menü|menu|menú|Einstellungen|settings|ajustes|impostazioni|configurações|Ansicht|Optionen|options|sistema|system|audio|Ton)[ \t]*(?:→|➜|➡|->)[ \t]*(?=\p{L})""")
    private val chemistry = Regex("""(?<![\p{L}\p{N}_])(?:CO₂|H₂O)(?![\p{L}\p{N}_])""")
    private val mixedHalf = Regex("""(?<![\w.,])([0-9]{1,12})[ \t]*½(?=[ \t]*(?:kg|g|l|L|Liter|Stunden|TL|EL)\b)""")
    private val polishHalf = Regex("""(?<![\p{L}\p{N}_.,])([0-9]{1,12})\h*½(?=\h*(?:kg|g|[lL]|h)\b)""")
    private val polishNumberLabel = Regex("""(?iu)\bnr\.?(?=\h+[0-9])""")
    private val polishYearMarker = Regex("""(?<=[0-9]{4}\h)r\.(?!\p{L})""")
    private val sentenceAfterYear = Regex("""\s+\p{Lu}""")
    private val polishMenu = Regex("""(?iu)\b(ustawienia|dźwięk|opcje|widok|powiadomienia)\h*(?:→|➜|➡|->)\h*(?=\p{L})""")
    private val polishStandaloneSymbol = Regex("""(?<![\p{L}\p{N}_])[%‰€£$°#@](?![\p{L}\p{N}_])""")
    private val polishSymbolNames = mapOf("%" to "procent", "‰" to "promil", "€" to "euro", "£" to "funt",
        "$" to "dolar", "°" to "stopień", "#" to "kratka", "@" to "małpa")
    private val shortPsalm = Regex("""(?i)\b(?:ps|psa|pss|sal|sl)\.?[ \t]+[0-9]""")
    private val englishVerse = Regex("""(?i)(?<!\w)(vv?)\.[ \t]*(?=[1-9][0-9]{0,2}(?![\w:]))""")
    private val verseShort = Regex("""(?<!\w)V\.[ \t]*(?=[1-9][0-9]{0,2}(?![\w:]))""")
    private val ratio = Regex("""(?i)\b(Spielstand|Ergebnis|Verhältnis|Maßstab|Bildformat|Format):?[ \t]+([0-9]{1,6})[ \t]*:[ \t]*([0-9]{1,6})(?![\w:])""")
    // A dotted date must not become a time without an explicit Uhr.
    private const val gap = """[ \t\u00a0\u202f]*"""
    private val dottedTime = Regex("""(?<![\w.,:/])(?:[01]?[0-9]|2[0-3])\.[0-5][0-9](?=$gap(?:(?:bis\b|[–—-])$gap(?:[01]?[0-9]|2[0-3])[:.][0-5][0-9]$gap)?Uhr\b)""")
    private val duration = Regex("""(?<![\w.,:/-])([0-9]{1,2}):([0-5][0-9])$gap(min|Minuten?|h|Stunden?)\b""")
    private val clockRange = Regex("""(?<![\w:])([0-9]{1,2}:[0-9]{2})(?:${gap}Uhr)?$gap[–—-]$gap(?=[0-9]{1,2}:[0-9]{2}(?![\w:]))""")
    private val clock = Regex("""(?<![\w.,:/-])([0-9]{1,2}):([0-9]{2})(?:${gap}Uhr)?(?![\w:]|[.,][0-9])""")
    private val proseColon = Regex("""(?<=\p{L}):(?=[ \t]+["„“«»\p{L}])""")
    private val semicolon = Regex("""[;；]+[ \t]*""")

    // Spellings | German | English | Spanish | Italian | Portuguese | Polish
    private const val symbolsTable = """
→ ⟶ ➜ ➝ ➞ ➟ ➠ ➡ ➔ ➙ ➤ ➥ ➲ ⇨ ⮕ ⟹ ⇒ ↦ ↪ -> --> => ==>|Pfeil nach rechts|right arrow|flecha a la derecha|freccia a destra|seta para a direita|strzałka w prawo
← ⟵ ⬅ ⇐ ⇦ ↩ <- <-- <==|Pfeil nach links|left arrow|flecha a la izquierda|freccia a sinistra|seta para a esquerda|strzałka w lewo
↑ ⬆ ⇧ ⤴ ▲|Pfeil nach oben|up arrow|flecha hacia arriba|freccia in alto|seta para cima|strzałka w górę
↓ ⬇ ⇩ ⤵ ▼|Pfeil nach unten|down arrow|flecha hacia abajo|freccia in basso|seta para baixo|strzałka w dół
↔ ⇔ ⟷ ⟺ <-> <=> <--> ⇄ ⇆|in beide Richtungen|both ways|en ambos sentidos|in entrambe le direzioni|nos dois sentidos|w obie strony
≤ <=|kleiner oder gleich|less than or equal to|menor o igual que|minore o uguale a|menor ou igual a|mniejsze lub równe
≥ >=|größer oder gleich|greater than or equal to|mayor o igual que|maggiore o uguale a|maior ou igual a|większe lub równe
<|kleiner als|less than|menor que|minore di|menor que|mniejsze niż
>|größer als|greater than|mayor que|maggiore di|maior que|większe niż
≠ !=|ungleich|not equal to|distinto de|diverso da|diferente de|różne od
= ==|gleich|equals|igual a|uguale a|igual a|równa się
≈ ≃ ≅|ungefähr|approximately|aproximadamente|circa|aproximadamente|w przybliżeniu
± +/-|plus minus|plus or minus|más o menos|più o meno|mais ou menos|plus minus
× ⋅|mal|times|por|per|vezes|razy
÷|geteilt durch|divided by|dividido por|diviso per|dividido por|podzielone przez
√|Wurzel aus|square root of|raíz cuadrada de|radice quadrata di|raiz quadrada de|pierwiastek z
∞|unendlich|infinity|infinito|infinito|infinito|nieskończoność
π|Pi|pi|pi|pi greco|pi|pi
½|ein halb|one half|un medio|un mezzo|um meio|pół
¼|ein Viertel|one quarter|un cuarto|un quarto|um quarto|jedna czwarta
¾|drei Viertel|three quarters|tres cuartos|tre quarti|três quartos|trzy czwarte
⅓|ein Drittel|one third|un tercio|un terzo|um terço|jedna trzecia
⅔|zwei Drittel|two thirds|dos tercios|due terzi|dois terços|dwie trzecie
§|Paragraph|section|sección|paragrafo|seção|paragraf
§§|Paragraphen|sections|secciones|paragrafi|seções|paragrafy
№|Nummer|number|número|numero|número|numer
& &&|und|and|y|e|e|i
©|Copyright|copyright|derechos de autor|diritto d'autore|direitos autorais|prawa autorskie
®|eingetragenes Warenzeichen|registered trademark|marca registrada|marchio registrato|marca registrada|zastrzeżony znak towarowy
✓ ✔ ✅ ☑|erledigt|done|hecho|fatto|concluído|gotowe
❌ ✗ ✘|Fehler|error|error|errore|erro|błąd
⚠ ❗|Achtung|warning|atención|attenzione|atenção|uwaga
ℹ|Hinweis|information|información|informazione|informação|informacja
💡|Tipp|tip|consejo|consiglio|dica|wskazówka
📎|Anhang|attachment|archivo adjunto|allegato|anexo|załącznik
🔋|Akku|battery|batería|batteria|bateria|bateria
📅|Termin|appointment|cita|appuntamento|compromisso|termin
📍|Standort|location|ubicación|posizione|localização|lokalizacja
☀|Sonne|sun|sol|sole|sol|słońce
🌧|Regen|rain|lluvia|pioggia|chuva|deszcz
❄|Schnee|snow|nieve|neve|neve|śnieg
• ▪ ◦ ▫ ¶|,|,|,|,|,|,
…|.|.|.|.|.|.
"""
}
