package kairos.i18n;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LanguageTest {

    @Test
    void portugueseSystemsGetPortugueseAndEveryOtherGetsEnglish() {
        assertEquals(Language.PORTUGUESE, Language.of(Locale.forLanguageTag("pt-BR")));
        assertEquals(Language.PORTUGUESE, Language.of(Locale.forLanguageTag("pt-PT")));
        assertEquals(Language.ENGLISH, Language.of(Locale.forLanguageTag("en-US")));
        assertEquals(Language.ENGLISH, Language.of(Locale.forLanguageTag("es-ES")));
        assertEquals(Language.ENGLISH, Language.of(Locale.ROOT));
    }

    @Test
    void theSystemLanguageComesFromTheDisplayLocale() {
        Locale previous = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.Category.DISPLAY, Locale.forLanguageTag("pt-BR"));
            assertEquals(Language.PORTUGUESE, Language.system());
            Locale.setDefault(Locale.Category.DISPLAY, Locale.forLanguageTag("de-DE"));
            assertEquals(Language.ENGLISH, Language.system());
        } finally {
            Locale.setDefault(Locale.Category.DISPLAY, previous);
        }
    }

    @Test
    void theNextLanguageGoesRoundAllOfThem() {
        assertEquals(Language.ENGLISH, Language.PORTUGUESE.next());
        assertEquals(Language.PORTUGUESE, Language.ENGLISH.next());
    }

    @Test
    void eachLanguageLoadsItsOwnTextsAndNumbers() {
        Messages portuguese = Messages.load(Language.PORTUGUESE);
        Messages english = Messages.load(Language.ENGLISH);
        assertEquals("Até a próxima!", portuguese.get("menu.goodbye"));
        assertEquals("See you next time!", english.get("menu.goodbye"));
        assertEquals("  +1.200 de ouro", portuguese.get("game.gold", 1200));
        assertEquals("  +1,200 gold", english.get("game.gold", 1200));
        assertEquals(Language.ENGLISH, english.language());
    }
}
