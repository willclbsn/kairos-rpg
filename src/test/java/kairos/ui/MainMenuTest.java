package kairos.ui;

import kairos.i18n.Messages;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuTest {

    @Test
    void aNewGameStartsWithTheClassChoiceAndComesBackToTheMenu() {
        Messages messages = Messages.load(Locale.forLanguageTag("pt-BR"));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream("1\n0\n0\n".getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        new MainMenu(new Terminal(in, out, messages), messages, new Style(false), TestDice.lucky()).run();
        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("1 - Novo jogo"));
        assertFalse(text.contains("Novo jogo [em breve]"));
        assertTrue(text.contains("Escolha a classe do personagem:"));
        assertTrue(text.contains("Até a próxima!"));
    }
}
