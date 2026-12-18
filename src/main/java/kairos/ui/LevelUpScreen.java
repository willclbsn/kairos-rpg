package kairos.ui;

import kairos.combat.Attribute;
import kairos.combat.Attributes;
import kairos.game.Hero;
import kairos.i18n.Messages;

import java.util.ArrayList;
import java.util.List;

final class LevelUpScreen {

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;

    LevelUpScreen(Terminal terminal, Messages messages, Style style) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
    }

    void distribute(Hero hero) {
        Attribute[] attributes = Attribute.values();
        int growth = attributes.length + 1;
        while (hero.points() > 0) {
            terminal.blankLine();
            terminal.show(messages.get("game.points", hero.points()));
            for (int i = 0; i < attributes.length; i++) {
                terminal.show(option(i + 1, messages.get("game.attribute-line", messages.get(attributes[i].nameKey()), hero.attributes().get(attributes[i]))));
            }
            String line = option(growth, messages.get("game.growth", growthText(hero.characterClass().growth())));
            terminal.show(hero.canApplyGrowth() ? line : style.muted(line + " " + messages.get("tag.whole-levels")));
            int choice = read(1, growth);
            Attributes before = hero.attributes();
            if (choice < growth) {
                hero.raise(attributes[choice - 1]);
            } else if (hero.canApplyGrowth()) {
                hero.applyGrowth();
            } else {
                terminal.show(messages.get("error.whole-levels"));
            }
            showRaised(before, hero.attributes());
        }
    }

    private void showRaised(Attributes before, Attributes after) {
        for (Attribute attribute : Attribute.values()) {
            if (after.get(attribute) != before.get(attribute)) {
                terminal.show(messages.get("game.raised", messages.get(attribute.nameKey()), after.get(attribute)));
            }
        }
    }

    private String growthText(Attributes growth) {
        List<String> parts = new ArrayList<>();
        for (Attribute attribute : Attribute.values()) {
            if (growth.get(attribute) > 0) {
                parts.add(messages.get("game.growth-part", growth.get(attribute), messages.get(attribute.nameKey())));
            }
        }
        return String.join(", ", parts);
    }

    private String option(int number, String text) {
        return number + " - " + text;
    }

    private int read(int min, int max) {
        return terminal.readNumber(min, max).orElseThrow(InputClosedException::new);
    }
}
