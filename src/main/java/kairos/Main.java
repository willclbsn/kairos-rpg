package kairos;

import kairos.game.Dice;
import kairos.i18n.Messages;
import kairos.ui.MainMenu;
import kairos.ui.Style;
import kairos.ui.Terminal;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        boolean colors = System.getenv("NO_COLOR") == null && !List.of(args).contains("--no-color");
        Messages messages = Messages.load(Locale.forLanguageTag("pt-BR"));
        Style style = new Style(colors);
        Terminal terminal = new Terminal(System.in, System.out, messages);
        new MainMenu(terminal, messages, style, new Dice(new Random())).run();
    }
}
