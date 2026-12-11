package org.pockettts.android.engine

import org.junit.Assert.*
import org.junit.Test
import java.util.Locale

class SpokenTextTest {
    private fun say(text: String, tag: String = "de-DE") = SpokenText.normalize(text, Locale.forLanguageTag(tag))

    @Test fun appointmentTimesAndExplicitDurations() {
        assertEquals("Der Termin ist von acht Uhr fünf bis zehn Uhr dreißig.", say("Der Termin ist von 08:05 bis 10:30 Uhr."))
        assertEquals("Der Termin ist von acht Uhr fünf bis zehn Uhr dreißig.", say("Der Termin ist von 08:05 Uhr bis 10:30 Uhr."))
        assertEquals("Der Termin ist von acht Uhr fünf bis zehn Uhr dreißig.", say("Der Termin ist von 08:05 bis 10:30."))
        assertEquals("Der Termin ist von acht Uhr fünf bis zehn Uhr dreißig.", say("Der Termin ist von 08:05 Uhr – 10:30 Uhr."))
        assertEquals("Der Termin ist von acht Uhr fünf bis zehn Uhr dreißig.", say("Der Termin ist von 08.05 bis 10.30 Uhr."))
        assertEquals("Der Termin ist von acht Uhr fünf bis zehn Uhr dreißig.", say("Der Termin ist von 08:05–10:30 Uhr."))
        assertEquals("Um ein Uhr eins und um neun Uhr.", say("Um 01:01 Uhr und um 09:00 Uhr."))
        assertEquals("Das dauert acht Minuten und fünf Sekunden.", say("Das dauert 8:05 Minuten."))
        assertEquals("Dauer eine Stunde und fünf Minuten.", say("Dauer 1:05 h."))
        assertEquals("Es dauert eine Sekunde.", say("Es dauert 0:01 min."))
    }

    @Test fun euroPricesAndDecimalPrecision() {
        assertEquals("drei Euro sechzehn Cent", say("3,16 €"))
        assertEquals("fünf Cent", say("0,05 €"))
        assertEquals("ein Euro ein Cent", say("1,01 Euro"))
        assertEquals("drei Euro", say("3,00 EUR"))
        assertEquals("null Euro", say("0,00 €"))
        assertEquals("ein Euro fünfzig Cent", say("1,5 €"))
        assertEquals("ein Cent", say("0,01 €"))
        assertEquals("minus drei Euro sechzehn Cent", say("-3,16 €"))
        assertEquals("drei Euro sechzehn Cent", say("€ 3,16"))
        assertEquals("drei Euro sechzehn Cent", say("EUR 3,16"))
        assertEquals("fünfunddreißig Cent pro Kilowattstunde", say("0,35 €/kWh"))
        assertEquals("null Komma drei fünf sieben Euro pro Kilowattstunde", say("0,357 €/kWh"))
        assertEquals("drei Komma eins sechs Kilogramm", say("3,16 kg"))
    }

    @Test fun rangesWithOneTrailingUnit() {
        assertEquals("acht Uhr fünf bis zehn Uhr dreißig", say("08.05-10.30 Uhr"))
        assertEquals("neunundneunzig Cent bis ein Euro neunundneunzig Cent", say("0,99–1,99 €"))
        assertEquals("von drei Euro sechzehn Cent bis vier Euro fünfundzwanzig Cent", say("von 3,16 bis 4,25 Euro"))
    }

    @Test fun unorderedListItemsKeepDistinctPauses() {
        fun parts(text: String) = SpokenText.synthesisParts(text, Locale.GERMANY)
        for (marker in listOf("-", "+", "*", "•", "◦", "▪", "▫", "‣", "●", "○", "–", "—")) {
            assertEquals(listOf("Einkauf.", "Brot.", "Milch.", "Äpfel!"),
                parts("Einkauf:\r\n  $marker Brot,\r\n$marker Milch\r\n\r\n$marker Äpfel!"))
        }
        assertEquals(listOf("Brot und Käse."), parts("•Brot\n•Käse"))
        assertEquals(listOf("Milch und Brot."), parts("- [ ] Milch\n- [x] Brot"))
        assertEquals(listOf("acht Uhr fünf.", "drei Euro sechzehn Cent."), parts("- 08:05 Uhr\n- 3,16 €"))
        assertEquals(listOf("Bread and Milk."), SpokenText.synthesisParts("* Bread\n* Milk", Locale.US))
        for (text in listOf("A - B", "Wort–Wort", "-5 °C\n+8 °C", "Erstens.\nZweitens.", "1. Eins\n2. Zwei",
                "08:05–10:30 Uhr", "3,16–4,25 €", "Vorher\n- - -\nNachher", "Ein Satz\nüber zwei Zeilen.")) {
            assertEquals(listOf(say(text)), parts(text))
        }
        assertEquals(listOf("Äpfel, Birnen und Bananen."), parts("– Äpfel\n– Birnen\n– Bananen"))
        assertEquals(listOf("Äpfel, Birnen und Bananen."), parts("• Äpfel • Birnen • Bananen"))
        assertEquals(listOf("Äpfel, Birnen und Bananen."), parts("Äpfel – Birnen – Bananen"))
        assertEquals(listOf("Tür schließen.", "Licht ausschalten."), parts("— Tür schließen\n— Licht ausschalten"))
        assertEquals("Das ist, wie gesagt, gut.", say("Das ist – wie gesagt – gut."))
        assertEquals("acht Uhr fünf bis zehn Uhr dreißig", say("08:05 – 10:30 Uhr"))
    }

    @Test fun germanVerseListsAndChapterChanges() {
        assertEquals("Johannes Kapitel drei, Vers sechzehn.", say("Joh 3,16."))
        assertEquals("Erster Korintherbrief Kapitel dreizehn, Verse vier bis sieben, Kapitel vierzehn, Vers eins.",
            say("1. Kor. 13,4–7; 14,1."))
        assertEquals("Psalm dreiundzwanzig, Verse eins bis vier", say("Ps 23,1–4"))
        assertEquals("Johannes Kapitel drei, Vers sechzehn bis Kapitel vier, Vers zwei", say("Joh 3,16–4,2"))
        assertEquals("Matthäus Kapitel fünf, Verse drei, fünf und sieben", say("Mt 5,3.5.7"))
        assertEquals("Erstes Buch Mose Kapitel eins, Vers eins", say("1. Mose 1,1"))
        assertEquals("Johannes Kapitel drei, Vers sechzehn und die folgenden Verse.", say("Joh. 3,16ff."))
        assertEquals("Johannes Kapitel drei, Verse sechzehn a bis siebzehn b", say("Joh 3,16a–17b"))
        assertEquals("Der sechzehnte Vers, Denn es ist so.", say("¹⁶Denn es ist so."))
    }

    @Test fun everydayValuesAndReferencesStayDistinct() {
        assertEquals("Um drei Uhr sechzehn kosten zwei Kilogramm drei Euro sechzehn Cent.",
            say("Um 3:16 Uhr kosten 2 kg 3,16 €."))
        assertEquals("Spielstand drei zu zwei, Format sechzehn zu neun.", say("Spielstand 3:2, Format 16:9."))
        assertEquals("acht Uhr fünf bis zehn Uhr dreißig", say("08:05–10:30 Uhr"))
        assertEquals("Version 1.2.3, 192.168.1.43, https://example.com/John3:16?a=5&b=4",
            say("Version 1.2.3, 192.168.1.43, https://example.com/John3:16?a=5&b=4"))
        assertEquals("Kaffee und Tee, Menü, dann Einstellungen, dann Ton.", say("Kaffee & Tee; Menü → Einstellungen → Ton."))
        assertEquals("Du hast recht, Das stimmt.", say("Du hast recht: Das stimmt."))
        assertEquals("zum Beispiel eins Komma fünf Liter und zwei Esslöffel", say("z. B. 1½ l und 2 EL"))
        assertEquals("drei minus zwei gleich eins", say("3-2=1"))
        assertEquals("Akku fünftausend Milliamperestunden", say("🔋 Akku 5000 mAh"))
        assertEquals("einhundert Megabit pro Sekunde und zwanzig Megabyte pro Sekunde", say("100 Mbit/s und 20 MB/s"))
        assertEquals("fünf Quadratmeter und zwölf Euro pro Kilogramm", say("5 m² und 12 €/kg"))
        assertEquals("un → deux", say("un → deux", "fr-FR"))
    }

    @Test fun englishReaderRequests() {
        assertEquals("John chapter three, verse sixteen", say("John 3:16", "en-US"))
        assertEquals("John chapter three, verses sixteen to eighteen and twenty", say("Jn. 3:16-18,20", "en-GB"))
        assertEquals("First Corinthians chapter thirteen, verses four to seven.", say("1 Cor. 13:4–7.", "en-US"))
        assertEquals("Second Timothy chapter three, verse sixteen", say("II Tim 3:16", "en-US"))
        assertEquals("Psalm twenty-three", say("Ps 23", "en-US"))
        assertEquals("verse sixteen", say("v. 16", "en-US"))
        assertEquals("John chapter three, verse sixteen to chapter four, verse two", say("John 3:16–4:2", "en-US"))
        assertEquals("Psalm twenty-three, verse one", say("Ps 23:1", "en-US"))
        assertEquals("There were five hundred thousand men.", say("There were 500,000 men.", "en-US"))
        assertEquals("John three sixteen PM", say("John 3:16 PM", "en-US"))
        assertEquals("one plus two equals three", say("1+2=3", "en-US"))
        assertEquals("See chapter three, verse sixteen.", say("See chapter 3, verse 16.", "en-US"))
    }

    @Test fun localizedReferences() {
        assertEquals("Juan capítulo tres, versículo dieciséis", say("Jn 3,16", "es-ES"))
        assertEquals("Giovanni capitolo tre, versetto sedici", say("Gv 3,16", "it-IT"))
        assertEquals("João capítulo três, versículo dezesseis", say("Jo 3:16", "pt-BR"))
        assertEquals("dos por tres igual a seis", say("2×3=6", "es-ES"))
        assertEquals("ad esempio due", say("ad es. 2", "it-IT"))
        assertEquals("uno e due", say("1 & 2", "it-IT"))
        assertEquals("dois mais três", say("2+3", "pt-PT"))
    }

    @Test fun everyBookAndAliasMatches() {
        for (language in listOf("de", "en", "es", "it", "pt")) {
            val refs = BibleReferences(language)
            val books = BibleBooks.names(language)
            assertEquals(73, books.values.toSet().size)
            for ((key, name) in books) {
                val expanded = refs.expand("$key 1:1")
                assertTrue("$language $key -> $expanded", expanded.startsWith(name) ||
                    (language == "de" && "Buch Mose" in expanded))
                assertFalse("$language $key", ':' in expanded)
            }
        }
    }
}
