package kairos;

import kairos.game.Dice;
import kairos.i18n.Language;
import kairos.i18n.Messages;
import kairos.ui.LanguageMenu;
import kairos.ui.MainMenu;
import kairos.ui.Style;
import kairos.ui.Terminal;

import java.util.List;
import java.util.Optional;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        boolean colors = System.getenv("NO_COLOR") == null && !List.of(args).contains("--no-color");
        Messages system = Messages.load(Language.system());
        Style style = new Style(colors);
        Terminal terminal = new Terminal(System.in, System.out, system);
        Optional<Language> language = new LanguageMenu(terminal, system, style).choose();
        if (language.isPresent()) {
            Messages messages = Messages.load(language.get());
            new MainMenu(terminal.withMessages(messages), messages, style, new Dice(new Random())).run();
        }
    }
}
