package org.pockettts.android.engine

/** Recognize an explicit book before numbers, clocks or decimal commas are expanded. */
internal class BibleReferences(private val language: String) {
    private val names = BibleBooks.names(language)
    private val words = when (language) {
        "de" -> Words("Kapitel", "Vers", "Verse", "bis", "und", "Psalm", "der folgende Vers", "die folgenden Verse")
        "es" -> Words("capítulo", "versículo", "versículos", "a", "y", "Salmo", "el versículo siguiente", "los siguientes versículos")
        "it" -> Words("capitolo", "versetto", "versetti", "a", "e", "Salmo", "il versetto seguente", "i versetti seguenti")
        "pt" -> Words("capítulo", "versículo", "versículos", "a", "e", "Salmo", "o versículo seguinte", "os versículos seguintes")
        "pl" -> Words("rozdział", "werset", "wersety", "do", "i", "Psalm", "następny werset", "następne wersety")
        else -> Words("chapter", "verse", "verses", "to", "and", "Psalm", "the following verse", "the following verses")
    }
    private val isGerman = language == "de"
    private val reference = run {
        val books = names.keys.sortedByDescending { it.length }.joinToString("|") { key ->
            if (key.first().isDigit()) {
                val n = key.first()
                val roman = "I".repeat(n.digitToInt())
                """(?:$n\.?$gap|$roman\.[ \t]*|$roman[ \t]+)""" + Regex.escape(key.drop(1))
            } else Regex.escape(key)
        }
        // Fixed bounds prevent a long punctuation sequence from exhausting the stack.
        val tail = if (language == "pl") "f{1,2}|s{1,2}|n{1,2}" else "ff?|ss?"
        val group = """$number$gap[:,]$gap$verse(?:(?:\.|,$gap)$verse){0,24}(?:$gap(?:$tail)(?!\p{L}))?"""
        Regex("""(?<![\p{L}\p{N}_./@])($books)\.?$gap($group(?:$gap;$gap$group){0,10})(?![\p{L}\p{N}_:]|[.,][0-9]|[ \t]*(?:Uhr|[ap]\.?m\.?|horas?)\b)""", RegexOption.IGNORE_CASE)
    }

    private val psalmShort = Regex("""(?<![\p{L}\p{N}_./@])(?:Ps|Psa|Pss|Sal|Sl)\.?[ \t]+($number)(?![\w:,]|\.[0-9])""", RegexOption.IGNORE_CASE)

    fun expand(text: String): String {
        val prepared = psalmShort.replace(text) {
            val alias = it.value.takeWhile(Char::isLetter).lowercase()
            if (names[alias] == words.psalm) words.psalm + " " + it.groupValues[1] else it.value
        }
        if (prepared.none { it == ':' || it == ',' }) return prepared
        return reference.replace(prepared) { match ->
            val book = match.groupValues[1]
            val raw = book.lowercase()
            if (language == "pl" && ((raw == "mi" && book == raw) ||
                    (raw == "na" && clockLikeReference.matches(match.groupValues[2])))) {
                return@replace match.value
            }
            val key = if (raw in names) raw else
                spaces.replace(romanPrefix.replace(raw) { it.groupValues[1].length.toString() }, "").replace(".", "")
            val name = if (isGerman && key.first().isDigit() && key.drop(1) in setOf("mose", "mos")) {
                listOf("", "Erstes", "Zweites", "Drittes", "Viertes", "Fünftes")[key.first().digitToInt()] + " Buch Mose"
            } else names[key] ?: return@replace match.value
            val psalm = name == words.psalm
            val title = if (psalm) name else words.chapter
            val groups = spaces.replace(match.groupValues[2].lowercase(), "").split(';')
            (if (psalm) "" else "$name ") + groups.joinToString(", ") { renderGroup(it, title) }
        }
    }

    private fun renderGroup(group: String, title: String): String {
        val split = group.indexOfAny(charArrayOf(':', ','))
        val chapter = group.take(split)
        val verses = group.drop(split + 1)
        val tail = when {
            verses.endsWith("ff") || verses.endsWith("ss") || verses.endsWith("nn") ->
                " " + words.and + " " + words.following
            verses.endsWith("f") || verses.endsWith("s") || verses.endsWith("n") ->
                " " + words.and + " " + words.next
            else -> ""
        }
        // John 3:16-18,20 lists verse 20. Joh 3,16-4,2 changes chapter.
        val pattern = if (group[split] == ':') colonVerses else versePattern
        val items = pattern.findAll(verses).map {
            val ends = it.value.split('-', '–', '—')
            val first = part(ends.first())
            if (ends.size == 1) first else {
                val last = ends.last().split(',', ':')
                val cross = if (last.size == 2) title + " " + last.first() + ", " + words.one + " " else ""
                first + " " + words.to + " " + cross + part(last.last())
            }
        }.toList()
        val plural = items.size > 1 || (dash.containsMatchIn(verses) && !items.first().contains(title))
        val label = if (plural) words.many else words.one
        val list = if (items.size == 1) items.first()
            else items.dropLast(1).joinToString(", ") + " " + words.and + " " + items.last()
        return "$title $chapter, $label $list$tail"
    }

    private fun part(value: String) = if (value.last().isLetter()) value.dropLast(1) + " " + value.last() else value

    private data class Words(val chapter: String, val one: String, val many: String, val to: String,
        val and: String, val psalm: String, val next: String, val following: String)

    private companion object {
        const val gap = """[ \t\u00a0\u202f]*"""
        const val number = """[1-9][0-9]{0,2}"""
        const val part = """$number[ab]?"""
        const val verse = """$part(?:$gap[-–—]$gap(?:$number[:,]$part|$part(?![:,][0-9])))?"""
        val versePattern = Regex(verse)
        val colonVerses = Regex("""$part(?:[-–—](?:$number:)?$part)?""")
        val dash = Regex("[-–—]")
        val spaces = Regex("""[ \t\u00a0\u202f]+""")
        val romanPrefix = Regex("""^(i{1,3})(?:\.|[ \t]+)""")
        val clockLikeReference = Regex("""(?:[01]?[0-9]|2[0-3]):[0-5][0-9]""")
    }
}
