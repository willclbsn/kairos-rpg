package kairos.ui;

import kairos.i18n.Language;
import kairos.i18n.Messages;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LanguageMenuTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @Test
    void theSystemLanguageComesFirstAndEachLanguageShowsItsOwnName() {
        choose(Language.PORTUGUESE, "1\n");
        assertTrue(text().contains("=== KAIROS RPG ===\n1 - Português\n2 - English\nDigite o número correspondente:"));
        output.reset();
        choose(Language.ENGLISH, "1\n");
        assertTrue(text().contains("=== KAIROS RPG ===\n1 - English\n2 - Português\nEnter the number of your choice:"));
    }

    @Test
    void theNumberChosenPicksTheLanguage() {
        assertEquals(Optional.of(Language.PORTUGUESE), choose(Language.PORTUGUESE, "1\n"));
        assertEquals(Optional.of(Language.ENGLISH), choose(Language.PORTUGUESE, "2\n"));
        assertEquals(Optional.of(Language.PORTUGUESE), choose(Language.ENGLISH, "2\n"));
    }

    @Test
    void untilTheChoiceErrorsComeInTheSystemLanguage() {
        assertEquals(Optional.of(Language.ENGLISH), choose(Language.ENGLISH, "0\nabc\n1\n"));
        assertTrue(text().contains("Invalid option."));
        assertTrue(text().contains("Enter numbers only."));
    }

    @Test
    void closingTheInputSaysGoodbyeInTheSystemLanguage() {
        assertEquals(Optional.empty(), choose(Language.PORTUGUESE, ""));
        assertTrue(text().strip().endsWith("Até a próxima!"));
    }

    private Optional<Language> choose(Language system, String input) {
        Messages messages = Messages.load(system);
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        return new LanguageMenu(new Terminal(in, out, messages), messages, new Style(false)).choose();
    }

    private String text() {
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
