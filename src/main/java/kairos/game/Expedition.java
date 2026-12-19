package kairos.game;

import kairos.combat.Ending;
import kairos.content.Dungeon;
import kairos.game.Effect.Coins;
import kairos.game.Effect.Find;

import static kairos.content.ItemType.MEDIUM_HEALTH_POTION;
import static kairos.content.ItemType.REMEDY;
import static kairos.content.ItemType.SMALL_FIRE_STONE;
import static kairos.content.ItemType.SMALL_ICE_STONE;
import static kairos.content.ItemType.SMALL_LIGHTNING_STONE;
import static kairos.content.ItemType.SMALL_WIND_STONE;

public final class Expedition {

    public static final int CHEST_CHANCE = 30;
    public static final EventTable CHESTS = new EventTable(
            new Event(3, "event.dungeon-chest", new Coins(20, 40)),
            new Event(1, "event.dungeon-chest", new Find(MEDIUM_HEALTH_POTION)),
            new Event(1, "event.dungeon-chest", new Find(REMEDY)),
            new Event(1, "event.dungeon-chest", new Find(SMALL_FIRE_STONE, SMALL_ICE_STONE, SMALL_LIGHTNING_STONE, SMALL_WIND_STONE)));

    private final Run run;
    private final Dungeon dungeon;
    private final Dice dice;
    private int cleared;
    private boolean finished;

    Expedition(Run run, Dungeon dungeon, Dice dice) {
        this.run = run;
        this.dungeon = dungeon;
        this.dice = dice;
    }

    public Dungeon dungeon() {
        return dungeon;
    }

    public int cleared() {
        return cleared;
    }

    public boolean bossNext() {
        return cleared == dungeon.encounters();
    }

    public boolean finished() {
        return finished || run.over();
    }

    public void advance(GameLog log) {
        requireOngoing();
        boolean boss = bossNext();
        Ending ending = run.fight(boss ? dungeon.boss() : dungeon.rollEncounter(dice), log);
        if (ending != Ending.VICTORY) {
            finished = true;
            if (ending != Ending.DEFEAT && run.onLastDay()) {
                run.runOutOfTime();
            }
        } else if (boss) {
            finished = true;
            run.win();
        } else {
            cleared++;
            if (dice.chance(CHEST_CHANCE)) {
                run.drawEvent(CHESTS, Location.DUNGEON, log);
            }
        }
    }

    public boolean canLeave() {
        return !finished() && !run.onLastDay();
    }

    public void leave() {
        if (!canLeave()) {
            throw new IllegalStateException("The expedition cannot be left now");
        }
        finished = true;
    }

    private void requireOngoing() {
        if (finished()) {
            throw new IllegalStateException("The expedition is over");
        }
    }
}
