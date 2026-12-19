package kairos.ui;

import kairos.combat.Item;
import kairos.content.Equipment;
import kairos.game.GameLog;
import kairos.game.Hero;
import kairos.game.Run;
import kairos.i18n.Messages;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

final class InventoryScreen {

    private static final int BACK = 0;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;
    private final Wording wording;

    InventoryScreen(Terminal terminal, Messages messages, Style style, Wording wording) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
        this.wording = wording;
    }

    void open(Run run, GameLog log) {
        while (true) {
            Hero hero = run.hero();
            List<Item> items = hero.bag().items();
            List<Equipment> stored = hero.stash().stream().distinct().toList();
            terminal.blankLine();
            terminal.show(style.bold(messages.get("inventory.title")));
            terminal.show(status(hero));
            terminal.show(messages.get("inventory.equipped", wording.equipment(hero.weapon()), wording.bonus(hero.weapon()),
                    wording.equipment(hero.armor()), wording.bonus(hero.armor())));
            if (items.isEmpty() && stored.isEmpty()) {
                terminal.show(messages.get("inventory.empty"));
            }
            if (!items.isEmpty()) {
                terminal.show(messages.get("section.consumables"));
            }
            for (int i = 0; i < items.size(); i++) {
                Item item = items.get(i);
                String line = option(i + 1, messages.get("inventory.line",
                        messages.get(item.nameKey()), hero.bag().count(item), wording.item(item)));
                terminal.show(tagged(line, blocker(hero, item)));
            }
            if (!stored.isEmpty()) {
                terminal.show(messages.get("section.stash"));
            }
            for (int i = 0; i < stored.size(); i++) {
                Equipment equipment = stored.get(i);
                String line = option(items.size() + i + 1, messages.get("inventory.line",
                        wording.equipment(equipment), Collections.frequency(hero.stash(), equipment), wording.bonus(equipment)));
                terminal.show(tagged(line, blocker(hero, equipment)));
            }
            if (!hero.notes().isEmpty()) {
                terminal.show(messages.get("section.notes"));
                hero.notes().forEach(note -> terminal.show(messages.get("inventory.note", messages.get(note))));
            }
            terminal.show(option(BACK, messages.get("menu.back")));
            int choice = read(BACK, items.size() + stored.size());
            if (choice == BACK) {
                return;
            }
            if (choice <= items.size()) {
                Item item = items.get(choice - 1);
                Optional<Blocker> blocker = blocker(hero, item);
                if (blocker.isPresent()) {
                    terminal.show(messages.get(blocker.get().error()));
                } else {
                    run.use(item, log);
                }
            } else {
                Equipment equipment = stored.get(choice - items.size() - 1);
                Optional<Blocker> blocker = blocker(hero, equipment);
                if (blocker.isPresent()) {
                    terminal.show(messages.get(blocker.get().error()));
                } else {
                    run.equip(equipment, log);
                }
            }
        }
    }

    private Optional<Blocker> blocker(Hero hero, Item item) {
        if (hero.battleOnly(item)) {
            return Optional.of(Blocker.BATTLE_ONLY);
        }
        return hero.canUse(item) ? Optional.empty() : Optional.of(Blocker.NO_EFFECT);
    }

    private Optional<Blocker> blocker(Hero hero, Equipment equipment) {
        return hero.canEquip(equipment) ? Optional.empty() : Optional.of(Blocker.WRONG_WEAPON);
    }

    private String tagged(String line, Optional<Blocker> blocker) {
        return blocker.map(found -> style.muted(line + " " + messages.get(found.tag()))).orElse(line);
    }

    private String status(Hero hero) {
        String key = hero.maxMana() > 0 ? "inventory.status-mana" : "inventory.status";
        return messages.get(key, hero.hp(), hero.maxHp(), hero.gold(), hero.mana(), hero.maxMana());
    }

    private String option(int number, String text) {
        return number + " - " + text;
    }

    private int read(int min, int max) {
        return terminal.readNumber(min, max).orElseThrow(InputClosedException::new);
    }

    private enum Blocker {
        BATTLE_ONLY("tag.battle-only", "error.battle-only"),
        NO_EFFECT("tag.no-effect", "error.no-effect"),
        WRONG_WEAPON("tag.wrong-weapon", "error.wrong-weapon");

        private final String tag;
        private final String error;

        Blocker(String tag, String error) {
            this.tag = tag;
            this.error = error;
        }

        String tag() {
            return tag;
        }

        String error() {
            return error;
        }
    }
}
