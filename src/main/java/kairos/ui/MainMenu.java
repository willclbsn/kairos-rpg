package kairos.ui;

import kairos.game.Dice;
import kairos.i18n.Messages;

import java.util.OptionalInt;

public final class MainMenu {

    private static final int NEW_GAME = 1;
    private static final int EXIT = 0;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;
    private final Dice dice;

    public MainMenu(Terminal terminal, Messages messages, Style style, Dice dice) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
        this.dice = dice;
    }

    public void run() {
        while (true) {
            render();
            OptionalInt choice = terminal.readNumber();
            if (choice.isEmpty() || choice.getAsInt() == EXIT) {
                terminal.show(messages.get("menu.goodbye"));
                return;
            }
            switch (choice.getAsInt()) {
                case NEW_GAME -> new GameScreen(terminal, messages, style, dice).play();
                default -> terminal.show(messages.get("error.invalid-option"));
            }
            terminal.blankLine();
        }
    }

    private void render() {
        terminal.show(style.bold("=== " + messages.get("game.title") + " ==="));
        terminal.show(option(NEW_GAME, "menu.new-game"));
        terminal.show(option(EXIT, "menu.exit"));
    }

    private String option(int number, String key) {
        return number + " - " + messages.get(key);
    }
}
