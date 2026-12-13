package kairos.ui;

import kairos.i18n.Messages;

import java.util.OptionalInt;

public final class MainMenu {

    private static final int NEW_GAME = 1;
    private static final int EXIT = 0;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;

    public MainMenu(Terminal terminal, Messages messages, Style style) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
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
                case NEW_GAME -> terminal.show(messages.get("menu.unavailable"));
                default -> terminal.show(messages.get("error.invalid-option"));
            }
            terminal.blankLine();
        }
    }

    private void render() {
        terminal.show(style.bold("=== " + messages.get("game.title") + " ==="));
        terminal.show(style.muted(option(NEW_GAME, "menu.new-game") + " " + messages.get("tag.coming-soon")));
        terminal.show(option(EXIT, "menu.exit"));
    }

    private String option(int number, String key) {
        return number + " - " + messages.get(key);
    }
}
