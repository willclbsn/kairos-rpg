package kairos.ui;

import kairos.i18n.Language;
import kairos.i18n.Messages;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public final class LanguageMenu {

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;

    public LanguageMenu(Terminal terminal, Messages messages, Style style) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
    }

    public Optional<Language> choose() {
        List<Language> languages = new ArrayList<>(List.of(Language.values()));
        languages.remove(messages.language());
        languages.addFirst(messages.language());
        terminal.show(style.bold("=== " + messages.get("game.title") + " ==="));
        for (int i = 0; i < languages.size(); i++) {
            terminal.show((i + 1) + " - " + Messages.load(languages.get(i)).get("language.name"));
        }
        OptionalInt choice = terminal.readNumber(1, languages.size());
        if (choice.isEmpty()) {
            terminal.show(messages.get("menu.goodbye"));
            return Optional.empty();
        }
        terminal.blankLine();
        return Optional.of(languages.get(choice.getAsInt() - 1));
    }
}
