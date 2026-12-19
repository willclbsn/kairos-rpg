package kairos.ui;

import kairos.content.Dungeon;
import kairos.game.Expedition;
import kairos.game.GameLog;
import kairos.game.Hero;
import kairos.game.Run;
import kairos.i18n.Messages;

final class DungeonScreen {

    private static final int LEAVE = 0;
    private static final int ONWARD = 1;
    private static final int BAG = 2;
    private static final int YES = 1;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;
    private final InventoryScreen inventory;
    private final LevelUpScreen levelUp;

    DungeonScreen(Terminal terminal, Messages messages, Style style, InventoryScreen inventory, LevelUpScreen levelUp) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
        this.inventory = inventory;
        this.levelUp = levelUp;
    }

    void explore(Run run, Dungeon dungeon, GameLog log) {
        Expedition expedition = run.enter(dungeon);
        String name = messages.get(dungeon.nameKey());
        terminal.blankLine();
        terminal.show(messages.get("dungeon.entered", name));
        while (!expedition.finished()) {
            terminal.blankLine();
            terminal.show(style.bold(expedition.bossNext()
                    ? messages.get("dungeon.boss-room")
                    : messages.get("dungeon.encounter", expedition.cleared() + 1, dungeon.encounters())));
            expedition.advance(log);
            if (!expedition.finished()) {
                levelUp.distribute(run.hero());
                if (!pressOn(run, expedition, log)) {
                    expedition.leave();
                }
            }
        }
        if (run.won()) {
            showVictory(run, dungeon);
        } else if (run.timeUp()) {
            showTimeUp(run, dungeon);
        } else if (!run.over()) {
            terminal.blankLine();
            terminal.show(messages.get("dungeon.left", name));
        }
    }

    private boolean pressOn(Run run, Expedition expedition, GameLog log) {
        while (true) {
            terminal.blankLine();
            terminal.show(status(run, expedition));
            terminal.show(option(ONWARD, expedition.bossNext()
                    ? messages.get("dungeon.next-boss")
                    : messages.get("dungeon.next", expedition.cleared() + 1)));
            terminal.show(option(BAG, messages.get("game.inventory")));
            boolean canLeave = expedition.canLeave();
            if (canLeave) {
                terminal.show(option(LEAVE, messages.get("dungeon.leave")));
            }
            int choice = read(canLeave ? LEAVE : ONWARD, BAG);
            if (choice == ONWARD) {
                return true;
            }
            if (choice == BAG) {
                inventory.open(run, log);
            } else if (confirm(messages.get("dungeon.confirm-leave"))) {
                return false;
            }
        }
    }

    private void showVictory(Run run, Dungeon dungeon) {
        terminal.blankLine();
        terminal.show(style.bold(messages.get("game.victory")));
        terminal.show(messages.get("game.won", messages.get(dungeon.boss().nameKey()), run.day(), run.hero().level()));
        terminal.show(messages.get("game.thanks"));
    }

    private void showTimeUp(Run run, Dungeon dungeon) {
        terminal.blankLine();
        terminal.show(style.bold(messages.get("game.time-up-title")));
        terminal.show(messages.get("game.time-up", messages.get(dungeon.boss().nameKey()), run.day(), run.hero().level()));
    }

    private String status(Run run, Expedition expedition) {
        Hero hero = run.hero();
        String key = hero.maxMana() > 0 ? "dungeon.status-mana" : "dungeon.status";
        return messages.get(key, messages.get(hero.characterClass().nameKey()), hero.level(), hero.experience(),
                hero.experienceToNextLevel(), hero.hp(), hero.maxHp(), hero.gold(), expedition.cleared(),
                expedition.dungeon().encounters(), hero.mana(), hero.maxMana(), run.day(), Run.LAST_DAY);
    }

    private boolean confirm(String question) {
        terminal.show(question);
        terminal.show(option(YES, messages.get("option.yes")));
        terminal.show(option(LEAVE, messages.get("option.no")));
        return read(LEAVE, YES) == YES;
    }

    private String option(int number, String text) {
        return number + " - " + text;
    }

    private int read(int min, int max) {
        return terminal.readNumber(min, max).orElseThrow(InputClosedException::new);
    }
}
