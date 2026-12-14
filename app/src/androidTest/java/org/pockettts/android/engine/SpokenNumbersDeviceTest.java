package org.pockettts.android.engine;

import java.util.Locale;

/** Verify number preparation in the installed Android application as well. */
final class SpokenNumbersDeviceTest {
    static void run() {
        checkSpeech("de-DE", "08:05–10:30 Uhr", "acht Uhr fünf bis zehn Uhr dreißig");
        checkSpeech("en-US", "€3.16", "three euros and sixteen cents");
        checkSpeech("es-ES", "1,01 €", "un euro con un céntimo");
        checkSpeech("it-IT", "08:05–10:30", "otto e cinque alle dieci e mezza");
        checkSpeech("pt-PT", "– pão\n– leite", "pão e leite.");
        checkSpeech("en-US", "John 3:16", "John chapter three, verse sixteen");
        checkSpeech("en-US", "Head to your drop-off at 57A Jones St.",
                "Head to your drop-off at fifty-seven A Jones St.");
        checkSpeech("en-US", "The cable is rated for 57A.", "The cable is rated for fifty-seven amperes.");
        checkSpeech("de-DE", "Hauptstraße 57A.", "Hauptstraße siebenundfünfzig A.");
        checkSpeech("es-ES", "Calle Mayor 57A.", "Calle Mayor cincuenta y siete A.");
        checkSpeech("it-IT", "Via Roma 57A.", "Via Roma cinquantasette A.");
        checkSpeech("pt-BR", "Rua das Flores 57A.", "Rua das Flores cinquenta e sete A.");
        check(Locale.US, "There were 500,000 men.", "There were five hundred thousand men.");
        check(Locale.UK, "500000", "five hundred thousand");
        check(Locale.GERMANY, "Es waren 500.000 Menschen.", "Es waren fünfhunderttausend Menschen.");
        check(Locale.GERMANY, "500000", "fünfhunderttausend");
        check(Locale.US, "1,000,000,000", "one billion");
        check(Locale.GERMANY, "1.000.000.000", "eine Milliarde");
        String unchanged = "000500 v500000 500000.wav 13:500000 192.168.1.43 .500000";
        check(Locale.US, unchanged, unchanged);
        check(Locale.US, "On 05/01/2026 it weighs 2.5 kg.",
                "On May first, two thousand twenty-six it weighs two point five kilograms.");
        check(Locale.UK, "On 05/01/2026", "On the fifth of January two thousand twenty-six");
        check(Locale.forLanguageTag("es-ES"), "2.º puesto con 2 kg", "segundo puesto con dos kilogramos");
        check(Locale.ITALY, "Il 1 maggio 2026 con 2 kg.", "Il primo maggio duemilaventisei con due chilogrammi.");
        check(Locale.forLanguageTag("pt-PT"), "1. Abrir\n2) Guardar", "primeiro, Abrir\nsegundo, Guardar");
        check(Locale.GERMANY, "500,000 und 500.000,25",
                "fünfhundert Komma null null null und fünfhunderttausend Komma zwei fünf");
        check(Locale.GERMANY, "Am 1.5.2026 ist der 3. Termin.",
                "Am ersten Mai zweitausendsechsundzwanzig ist der dritte Termin.");
        check(Locale.GERMANY, "1. Öffnen\n2) Prüfen\n3. Speichern",
                "erstens, Öffnen\nzweitens, Prüfen\ndrittens, Speichern");
        check(Locale.GERMANY, "Das wiegt 2,5 kg. In der Flasche ist 1 l.",
                "Das wiegt zwei Komma fünf Kilogramm. In der Flasche ist ein Liter.");
        check(Locale.GERMANY, "Heute sind es 20°C und 60 % Luftfeuchtigkeit.",
                "Heute sind es zwanzig Grad Celsius und sechzig Prozent Luftfeuchtigkeit.");
        check(Locale.FRANCE, "500,000", "500,000");
        check(Locale.US, "Five hundred thousand men.", "Five hundred thousand men.");
    }

    private static void checkSpeech(String tag, String input, String expected) {
        String actual = String.join(" ", SpokenText.INSTANCE.synthesisParts(input, Locale.forLanguageTag(tag)));
        if (!expected.equals(actual)) throw new AssertionError(tag + " " + input + " -> " + actual);
    }

    private static void check(Locale locale, String input, String expected) {
        String actual = SpokenNumbers.INSTANCE.normalize(input, locale);
        if (!expected.equals(actual)) {
            throw new AssertionError(locale + ": " + input + " -> " + actual + "; expected " + expected);
        }
    }
}
