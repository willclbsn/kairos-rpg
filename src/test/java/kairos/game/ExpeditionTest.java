package kairos.game;

import kairos.combat.Action;
import kairos.combat.BattleLog;
import kairos.combat.Ending;
import kairos.combat.Tactic;
import kairos.content.CharacterClass;
import kairos.content.Dungeon;
import kairos.content.ItemType;
import kairos.game.Effect.Coins;
import kairos.game.Effect.Find;
import kairos.game.GameEvent.BattleEnded;
import kairos.game.GameEvent.Died;
import kairos.game.GameEvent.EventDrawn;
import kairos.game.GameEvent.ExperienceGained;
import kairos.game.GameEvent.GoldGained;
import kairos.support.Heroes;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpeditionTest {

    private static final Tactic ATTACK = (actor, own, foes) -> new Action.Attack(foes.living().getFirst());
    private static final Tactic FLEE = (actor, own, foes) -> new Action.Flee();

    private final List<GameEvent> events = new ArrayList<>();

    @Test
    void theDungeonOpensOnlyWithEveryActionOfTheDayLeft() {
        Run run = run(Hero.start(CharacterClass.WARRIOR), ATTACK);
        assertTrue(run.canEnterDungeon());
        run.perform(Activity.PRACTICE, events::add);
        assertFalse(run.canEnterDungeon());
        assertThrows(IllegalStateException.class, () -> run.enter(Dungeon.DUNGEON_1));
    }

    @Test
    void enteringTakesTheWholeDay() {
        Run run = run(Hero.start(CharacterClass.WARRIOR), ATTACK);
        Expedition expedition = run.enter(Dungeon.DUNGEON_1);
        assertEquals(Dungeon.DUNGEON_1, expedition.dungeon());
        assertEquals(0, run.actionsLeft());
        assertFalse(run.canPerform(Activity.PRACTICE));
        assertFalse(run.canEnterDungeon());
        assertEquals(0, expedition.cleared());
        assertFalse(expedition.bossNext());
        assertFalse(expedition.finished());
    }

    @Test
    void threeEncountersComeBeforeTheBossAndEachMayLeaveAChest() {
        Run run = run(Heroes.champion(), ATTACK);
        Expedition expedition = run.enter(Dungeon.DUNGEON_1);
        for (int encounter = 1; encounter <= Dungeon.DUNGEON_1.encounters(); encounter++) {
            assertFalse(expedition.bossNext());
            expedition.advance(events::add);
            assertEquals(encounter, expedition.cleared());
        }
        assertTrue(expedition.bossNext());
        assertFalse(expedition.finished());
        assertEquals(3, events.stream().filter(new BattleEnded(Ending.VICTORY)::equals).count());
        EventDrawn chest = new EventDrawn(Expedition.CHESTS.events().getFirst());
        assertEquals(3, events.stream().filter(chest::equals).count());
        assertEquals(chest, events.get(events.size() - 2));
        assertEquals(new GoldGained(20), events.getLast());
    }

    @Test
    void beatingTheBossWinsTheRun() {
        Run run = run(Heroes.champion(), ATTACK);
        Expedition expedition = run.enter(Dungeon.DUNGEON_1);
        for (int fight = 0; fight <= Dungeon.DUNGEON_1.encounters(); fight++) {
            expedition.advance(events::add);
        }
        assertTrue(run.won());
        assertTrue(run.over());
        assertTrue(expedition.finished());
        int end = events.lastIndexOf(new BattleEnded(Ending.VICTORY));
        assertEquals(List.of(new BattleEnded(Ending.VICTORY), new GoldGained(80), new ExperienceGained(150)),
                events.subList(end, end + 3));
        assertThrows(IllegalStateException.class, () -> expedition.advance(events::add));
        assertFalse(run.canEnterDungeon());
        assertFalse(run.canPerform(Activity.PRACTICE));
    }

    @Test
    void leavingEndsTheVisitAndTheNextOneStartsOver() {
        Run run = run(Heroes.champion(), ATTACK);
        Expedition first = run.enter(Dungeon.DUNGEON_1);
        first.advance(events::add);
        first.leave();
        assertTrue(first.finished());
        assertFalse(run.over());
        assertThrows(IllegalStateException.class, first::leave);
        run.spendNight(Lodging.CAMP, events::add);
        Expedition second = run.enter(Dungeon.DUNGEON_1);
        assertEquals(0, second.cleared());
    }

    @Test
    void fleeingFromAnEncounterEndsTheVisit() {
        Run run = run(Hero.start(CharacterClass.WARRIOR), FLEE);
        Expedition expedition = run.enter(Dungeon.DUNGEON_1);
        expedition.advance(events::add);
        assertEquals(List.of(new BattleEnded(Ending.ESCAPE)), events);
        assertTrue(expedition.finished());
        assertEquals(0, expedition.cleared());
        assertFalse(run.over());
        assertFalse(run.timeUp());
    }

    @Test
    void theRunLastsFifteenDaysAndTheLastOneBelongsToTheDungeon() {
        Run run = run(Hero.start(CharacterClass.WARRIOR), ATTACK);
        assertEquals(15, Run.LAST_DAY);
        assertFalse(run.onLastDay());
        toLastDay(run);
        assertEquals(15, run.day());
        assertTrue(run.onLastDay());
        assertFalse(run.canPerform(Activity.PRACTICE));
        assertThrows(IllegalStateException.class, () -> run.perform(Activity.PRACTICE, events::add));
        assertThrows(IllegalStateException.class, () -> run.spendNight(Lodging.CAMP, events::add));
        assertTrue(run.canEnterDungeon());
        assertEquals(Dungeon.DUNGEON_1, run.finalDungeon());
    }

    @Test
    void thereIsNoLeavingTheDungeonOnTheLastDay() {
        Run run = run(Heroes.champion(), ATTACK);
        Expedition earlier = run.enter(Dungeon.DUNGEON_1);
        assertTrue(earlier.canLeave());
        earlier.leave();
        assertFalse(earlier.canLeave());
        toLastDay(run);
        Expedition last = run.enter(Dungeon.DUNGEON_1);
        assertFalse(last.canLeave());
        assertThrows(IllegalStateException.class, last::leave);
    }

    @Test
    void fleeingOnTheLastDayRunsOutTheClock() {
        Run run = run(Hero.start(CharacterClass.WARRIOR), FLEE);
        toLastDay(run);
        Expedition expedition = run.enter(Dungeon.DUNGEON_1);
        expedition.advance(events::add);
        assertEquals(List.of(new BattleEnded(Ending.ESCAPE)), events);
        assertTrue(expedition.finished());
        assertTrue(run.timeUp());
        assertTrue(run.over());
        assertFalse(run.won());
    }

    @Test
    void fallingOnTheLastDayIsStillADeath() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        Run run = run(hero, ATTACK);
        toLastDay(run);
        hero.lose(100);
        run.enter(Dungeon.DUNGEON_1).advance(events::add);
        assertEquals(List.of(new BattleEnded(Ending.DEFEAT), new Died(15, 1)), events);
        assertTrue(run.over());
        assertFalse(run.timeUp());
    }

    @Test
    void beatingTheBossOnTheLastDayStillWins() {
        Run run = run(Heroes.champion(), ATTACK);
        toLastDay(run);
        Expedition expedition = run.enter(Dungeon.DUNGEON_1);
        while (!expedition.finished()) {
            expedition.advance(events::add);
        }
        assertTrue(run.won());
        assertFalse(run.timeUp());
    }

    @Test
    void fallingInTheDungeonEndsTheRun() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        hero.lose(100);
        Run run = run(hero, ATTACK);
        Expedition expedition = run.enter(Dungeon.DUNGEON_1);
        expedition.advance(events::add);
        assertEquals(List.of(new BattleEnded(Ending.DEFEAT), new Died(1, 1)), events);
        assertTrue(expedition.finished());
        assertTrue(run.over());
        assertFalse(run.won());
    }

    @Test
    void chestsHoldGoldHalfOfTheTimeAndOneOfThreeConsumablesOtherwise() {
        assertEquals(30, Expedition.CHEST_CHANCE);
        assertEquals(6, Expedition.CHESTS.totalWeight());
        List<Event> chests = Expedition.CHESTS.events();
        assertEquals(new Event(3, "event.dungeon-chest", new Coins(20, 40)), chests.get(0));
        assertEquals(new Event(1, "event.dungeon-chest", new Find(ItemType.MEDIUM_HEALTH_POTION)), chests.get(1));
        assertEquals(new Event(1, "event.dungeon-chest", new Find(ItemType.REMEDY)), chests.get(2));
        assertEquals(new Event(1, "event.dungeon-chest", new Find(ItemType.SMALL_FIRE_STONE, ItemType.SMALL_ICE_STONE,
                ItemType.SMALL_LIGHTNING_STONE, ItemType.SMALL_WIND_STONE)), chests.get(3));
    }

    private static void toLastDay(Run run) {
        while (!run.onLastDay()) {
            run.spendNight(Lodging.CAMP, GameLog.silent());
        }
    }

    private static Run run(Hero hero, Tactic tactic) {
        return new Run(hero, TestDice.lucky(), tactic, BattleLog.silent());
    }
}
