package org.pockettts.android.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class LocalizedSpeechTest {
    private fun check(tag: String, input: String, expected: String) {
        assertEquals("$tag $input", expected, SpokenText.normalize(input, Locale.forLanguageTag(tag)))
    }

    @Test fun shortListsUseTheLanguageOfTheModel() {
        for ((tag, words, expected) in listOf(
            Triple("de-DE", "Brot Milch Käse", "Brot, Milch und Käse."),
            Triple("en-US", "bread milk cheese", "bread, milk and cheese."),
            Triple("es-ES", "pan leche queso", "pan, leche y queso."),
            Triple("it-IT", "pane latte formaggio", "pane, latte e formaggio."),
            Triple("pt-BR", "pão leite queijo", "pão, leite e queijo."),
            Triple("pl-PL", "chleb mleko ser", "chleb, mleko i ser.")
        )) {
            val locale = Locale.forLanguageTag(tag)
            val items = words.split(" ")
            for (input in listOf(items.joinToString(" – "), items.joinToString(" — ", "— "),
                    items.joinToString("\n– ", "– "), items.joinToString(" • ", "• "))) {
                assertEquals(input, listOf(expected), SpokenText.synthesisParts(input, locale))
            }
            assertEquals(listOf("Intro.", expected),
                SpokenText.synthesisParts("Intro: – " + items.joinToString(" – "), locale))
            assertEquals(listOf("Alpha beta.", "Gamma delta."),
                SpokenText.synthesisParts("— Alpha beta\n— Gamma delta", locale))
        }
        assertEquals(listOf("España e Italia."), SpokenText.synthesisParts("- España\n- Italia", Locale.forLanguageTag("es")))
        assertEquals(listOf("agua y hielo."), SpokenText.synthesisParts("- agua\n- hielo", Locale.forLanguageTag("es")))
    }

    @Test fun localAppointmentTimes() {
        check("en-US", "From 08:05–10:30.", "From five past eight to ten thirty.")
        check("en-GB", "At 09:00 and 8.05 am.", "At nine o'clock and five past eight am.")
        check("es-ES", "De las 08:05 a las 10:30.", "De las ocho y cinco a las diez y media.")
        check("it-IT", "Dalle 08:05–10:30.", "Dalle otto e cinque alle dieci e mezza.")
        check("pt-PT", "Das 08:05–10:30.", "Das oito e cinco às dez e meia.")
        check("pt-BR", "Às 02h05.", "Às duas e cinco.")
        check("es-ES", "A la 01:05.", "A la una y cinco.")
        check("it-IT", "Alle 01:00.", "All'una.")
    }

    @Test fun minutesOrHoursWithExplicitUnits() {
        check("en-GB", "1:05 h", "one hour and five minutes")
        check("en-US", "0:01 min", "one second")
        check("es-ES", "1:01 horas", "una hora y un minuto")
        check("it-IT", "8:05 minuti", "otto minuti e cinque secondi")
        check("pt-BR", "2:01 h", "duas horas e um minuto")
    }

    @Test fun wholeAmountsAndMinorUnits() {
        check("en-US", "€3.16", "three euros and sixteen cents")
        check("en-US", "$1.01", "one dollar and one cent")
        check("en-GB", "£0.05", "five pence")
        check("en-US", "1,234.50 EUR", "one thousand two hundred thirty-four euros and fifty cents")
        check("es-ES", "3,16 €", "tres euros con dieciséis céntimos")
        check("es-ES", "1,01 euro", "un euro con un céntimo")
        check("it-IT", "EUR 3,16", "tre euro e sedici centesimi")
        check("it-IT", "1,01 €", "un euro e un centesimo")
        check("pt-PT", "3,05 €", "três euros e cinco cêntimos")
        check("pt-BR", "R$ 3,50", "três reais e cinquenta centavos")
        check("pt-PT", "1,00 €", "um euro")
        check("en-US", "0.00 €", "zero euros")
        check("en-US", "-1.5 €", "minus one euro and fifty cents")
    }

    @Test fun priceRangesAndPrecision() {
        check("en-US", "0.99–1.99 €", "ninety-nine cents to one euro and ninety-nine cents")
        check("es-ES", "de 1,50 a 3,00 euros", "de un euro con cincuenta céntimos a tres euros")
        check("it-IT", "0,35 €/kg", "trentacinque centesimi al chilogrammo")
        check("pt-PT", "0,35 €/kWh", "trinta e cinco cêntimos por quilowatt-hora")
        check("en-US", "0.357 €/kWh", "zero point three five seven euros per kilowatt-hour")
        check("es-ES", "3,16 kg", "tres coma uno seis kilogramos")
    }

    @Test fun englishHouseNumbersRetainTheirLetterSuffixInStreetAddresses() {
        check("en-US", "Head to your drop-off at 57A Jones St.", "Head to your drop-off at fifty-seven A Jones St.")
        check("en-GB", "57 A Jones Street", "fifty-seven A Jones Street")
        check("en-AU", "Leave it at 57a O’Connell Rd.", "Leave it at fifty-seven A O’Connell Rd.")
        check("en-US", "Deliver to 11B 5th Ave.", "Deliver to eleven B fifth Ave.")
        check("en-US", "Head to Jones St, 57A.", "Head to Jones St, fifty-seven A.")
    }

    @Test fun streetAddressesFollowTheSelectedModelLanguage() {
        check("de-DE", "Hauptstraße 57A.", "Hauptstraße siebenundfünfzig A.")
        check("de-DE", "Neue Straße 57 A", "Neue Straße siebenundfünfzig A")
        check("es-ES", "Calle de Alcalá, 57A.", "Calle de Alcalá, cincuenta y siete A.")
        check("it-IT", "Via Roma 57A.", "Via Roma cinquantasette A.")
        check("pt-BR", "Rua das Flores, 57A.", "Rua das Flores, cinquenta e sete A.")
        check("es-ES", "57A Avenida del Sol.", "cincuenta y siete A Avenida del Sol.")
        check("pt-PT", "57A Jones St.", "cinquenta e sete A Jones St.")
    }

    @Test fun compactElectricalUnitsStillExpandInAllSupportedLanguages() {
        check("de-DE", "57A am Kabel.", "siebenundfünfzig Ampere am Kabel.")
        check("en-US", "57A at the cable.", "fifty-seven amperes at the cable.")
        check("es-ES", "57A en el cable.", "cincuenta y siete amperios en el cable.")
        check("it-IT", "57A sul cavo.", "cinquantasette ampere sul cavo.")
        check("pt-BR", "57A no cabo.", "cinquenta e sete amperes no cabo.")
        check("it-IT", "57A via cavo.", "cinquantasette ampere via cavo.")
    }

    @Test fun englishElectricalUnitsStillExpandAroundAddressLikeText() {
        check("en-US", "Rated at 57A and 240 V.", "Rated at fifty-seven amperes and two hundred forty volts.")
        check("en-GB", "The cable carries 57 A on Jones St.", "The cable carries fifty-seven amperes on Jones St.")
        check("en-US", "The supply drops to 5.7 A near Jones St.", "The supply drops to five point seven amperes near Jones St.")
        check("en-US", "Firmware 57A, input 57A and 25W.", "Firmware 57A, input fifty-seven amperes and twenty-five watts.")
    }

    @Test fun identifiersAndBibleReferencesAreNotClockTimes() {
        for (tag in listOf("en-US", "es-ES", "it-IT", "pt-BR")) {
            for (input in listOf("24:61", "12:30:45", "v2:15", "192.168.1.43", "https://example.org/12:05/3.16€")) {
                check(tag, input, input)
            }
        }
        check("en-US", "John 3:16 at 08:05", "John chapter three, verse sixteen at five past eight")
        check("it-IT", "Gv 3:16", "Giovanni capitolo tre, versetto sedici")
        check("pt-BR", "Jo 3:16", "João capítulo três, versículo dezesseis")
        check("es-ES", "Jn 3:16", "Juan capítulo tres, versículo dieciséis")
    }

    @Test fun polishClocksAndDates() {
        check("pl-PL", "Spotkanie odbędzie się o 8:05.", "Spotkanie odbędzie się o ósmej pięć.")
        check("pl-PL", "Od 08:05–10:30.", "Od ósmej pięć do dziesiątej trzydzieści.")
        check("pl-PL", "Na 08:05.", "Na ósmą pięć.")
        check("pl-PL", "O godz. 09.00.", "O dziewiątej.")
        check("pl-PL", "2:05 h", "dwie godziny i pięć minut")
        check("pl-PL", "0:01 min", "jedna sekunda")
        check("pl-PL", "01.05.2026", "pierwszy maja dwa tysiące dwudziestego szóstego")
        check("pl-PL", "Dnia 22 maja 2026 r.", "Dnia dwudziestego drugiego maja dwa tysiące dwudziestego szóstego roku.")
        check("pl-PL", "W 2026 r. zaczniemy.", "W dwa tysiące dwudziestym szóstym roku zaczniemy.")
        check("pl-PL", "Przed 12.06.2026.", "Przed dwunastym czerwca dwa tysiące dwudziestego szóstego.")
        check("pl-PL", "2026-12-29", "dwudziesty dziewiąty grudnia dwa tysiące dwudziestego szóstego")
        check("pl-PL", "Wynik 3:16.", "Wynik trzy do szesnastu.")
    }

    @Test fun polishNumbersPricesAndUnits() {
        check("pl-PL", "1 234,05", "tysiąc dwieście trzydzieści cztery przecinek zero pięć")
        check("pl-PL", "1. Otwórz\n2) Sprawdź\n3. Zapisz", "pierwszy, Otwórz\ndrugi, Sprawdź\ntrzeci, Zapisz")
        check("pl-PL", "3,16 zł", "trzy złote i szesnaście groszy")
        check("pl-PL", "PLN 21,05", "dwadzieścia jeden złotych i pięć groszy")
        check("pl-PL", "-0,02 zł", "minus dwa grosze")
        check("pl-PL", "0,35 zł/kg", "trzydzieści pięć groszy za kilogram")
        check("pl-PL", "1,50–3,00 zł", "od jednego złotego i pięćdziesięciu groszy do trzech złotych")
        check("pl-PL", "2 kg i 5 kg", "dwa kilogramy i pięć kilogramów")
        check("pl-PL", "do 2 kg", "do dwóch kilogramów")
        check("pl-PL", "1½ kg", "jeden przecinek pięć kilograma")
        check("pl-PL", "−3 °C i 2 h", "minus trzy stopnie Celsjusza i dwie godziny")
        check("pl-PL", "ul. Długa 57A", "ulica Długa pięćdziesiąt siedem A")
        check("pl-PL", "Prąd 57A", "Prąd pięćdziesiąt siedem amperów")
    }

    @Test fun polishSymbolsAndBibleReferencesReuseTheSharedRules() {
        check("pl-PL", "Ustawienia → dźwięk; np. 3 × 2 ≥ 5.", "Ustawienia, następnie dźwięk, na przykład trzy razy dwa większe lub równe pięć.")
        check("pl-PL", "Start → Meta", "Start strzałka w prawo Meta")
        check("pl-PL", "Nr 3: © 2026; ✅", "numer trzy, prawa autorskie dwa tysiące dwadzieścia sześć, gotowe")
        check("pl-PL", "J 3,16 i 1 Kor 13:4–7", "Ewangelia Jana rozdział trzy, werset szesnaście i Pierwszy List do Koryntian rozdział trzynaście, wersety cztery do siedmiu")
        check("pl-PL", "Ps 23", "Psalm dwadzieścia trzy")
        for (input in listOf("wersja 2.0.1", "12:30:45", "192.168.1.43", "https://example.org/12:05/3,16",
            "test3@example.org", "AB12", "31.02.2026")) {
            check("pl-PL", input, input)
        }
    }
}
