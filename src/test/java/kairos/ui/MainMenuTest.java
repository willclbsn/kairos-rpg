package kairos.ui;

import kairos.i18n.Language;
import kairos.i18n.Messages;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuTest {

    @Test
    void aNewGameStartsWithTheClassChoiceAndComesBackToTheMenu() {
        String text = play(Language.PORTUGUESE, "1\n0\n0\n");
        assertTrue(text.contains("1 - Novo jogo"));
        assertFalse(text.contains("Novo jogo [em breve]"));
        assertTrue(text.contains("Escolha a classe do personagem:"));
        assertTrue(text.contains("Até a próxima!"));
    }

    @Test
    void theMenuOffersTheOtherLanguageInItsOwnName() {
        assertTrue(play(Language.PORTUGUESE, "0\n").contains("2 - English"));
        assertTrue(play(Language.ENGLISH, "0\n").contains("2 - Português"));
    }

    @Test
    void switchingTheLanguageChangesTheMenuThePromptsAndTheGame() {
        String text = play(Language.PORTUGUESE, "2\n1\n0\n0\n");
        String after = text.substring(text.indexOf("1 - New game"));
        assertTrue(after.contains("2 - Português"));
        assertTrue(after.contains("Enter the number of your choice:"));
        assertTrue(after.contains("Choose your character class:"));
        assertTrue(after.contains("See you next time!"));
        assertFalse(after.contains("Digite o número correspondente:"));
    }

    @Test
    void switchingTwiceComesBackToTheFirstLanguage() {
        String text = play(Language.ENGLISH, "2\n2\n0\n");
        assertTrue(text.contains("1 - Novo jogo"));
        assertTrue(text.strip().endsWith("See you next time!"));
    }

    private String play(Language language, String input) {
        Messages messages = Messages.load(language);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        new MainMenu(new Terminal(in, out, messages), messages, new Style(false), TestDice.lucky()).run();
        return output.toString(StandardCharsets.UTF_8);
    }
}
