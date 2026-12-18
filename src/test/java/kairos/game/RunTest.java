package kairos.game;

import kairos.combat.Action;
import kairos.combat.BattleLog;
import kairos.combat.Ending;
import kairos.combat.Tactic;
import kairos.content.CharacterClass;
import kairos.content.ItemType;
import kairos.content.Material;
import kairos.game.GameEvent.BattleEnded;
import kairos.game.GameEvent.BountyPaid;
import kairos.game.GameEvent.DayStarted;
import kairos.game.GameEvent.Died;
import kairos.game.GameEvent.EventDrawn;
import kairos.game.GameEvent.ExperienceGained;
import kairos.game.GameEvent.GoldGained;
import kairos.game.GameEvent.GoldStolen;
import kairos.game.GameEvent.HealthLost;
import kairos.game.GameEvent.ItemFound;
import kairos.game.GameEvent.LevelReached;
import kairos.game.GameEvent.MaterialsSold;
import kairos.game.GameEvent.NightSpent;
import kairos.game.GameEvent.Recovered;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunTest {

    private final List<GameEvent> events = new ArrayList<>();

    @Test
    void eachDayHasThreeActionsAndEachActivitySpendsItsCost() {
        Run run = run(TestDice.lucky());
        assertEquals(1, run.day());
        assertEquals(3, run.actionsLeft());
        run.perform(Activity.PRACTICE, events::add);
        assertEquals(2, run.actionsLeft());
    }

    @Test
    void activitiesNeedEnoughActionsLeft() {
        Run run = run(TestDice.lucky());
        for (int i = 0; i < Run.ACTIONS_PER_DAY; i++) {
            run.perform(Activity.PRACTICE, events::add);
        }
        assertFalse(run.canPerform(Activity.PRACTICE));
        assertThrows(IllegalStateException.class, () -> run.perform(Activity.PRACTICE, events::add));
    }

    @Test
    void practiceGivesFiveToTenExperienceOrTwentyOnAGreatDay() {
        assertEquals(List.of(drawn(Activity.PRACTICE, 0), new ExperienceGained(5)), outcome(Activity.PRACTICE, 0));
        assertEquals(List.of(drawn(Activity.PRACTICE, 0), new ExperienceGained(10)), outcome(Activity.PRACTICE, 89));
        assertEquals(List.of(drawn(Activity.PRACTICE, 1), new ExperienceGained(20)), outcome(Activity.PRACTICE, 90));
    }

    @Test
    void helpingVillagersPaysGivesItemsOrTellsRumorsAndAlwaysTeaches() {
        assertEquals(List.of(drawn(Activity.HELP_VILLAGERS, 0), new GoldGained(8), new ExperienceGained(3)),
                outcome(Activity.HELP_VILLAGERS, 0));
        assertEquals(List.of(drawn(Activity.HELP_VILLAGERS, 1), new ItemFound(ItemType.ANTIDOTE.item()), new ExperienceGained(3)),
                outcome(Activity.HELP_VILLAGERS, 65));
        assertEquals(List.of(drawn(Activity.HELP_VILLAGERS, 2), new ExperienceGained(3)),
                outcome(Activity.HELP_VILLAGERS, 85));
        assertEquals(List.of(drawn(Activity.HELP_VILLAGERS, 3), new GoldGained(40), new ExperienceGained(3)),
                outcome(Activity.HELP_VILLAGERS, 95));
    }

    @Test
    void rewardsReachTheHero() {
        Run run = run(TestDice.rolling(65));
        run.perform(Activity.HELP_VILLAGERS, events::add);
        assertEquals(1, run.hero().bag().count(ItemType.ANTIDOTE.item()));
        assertEquals(3, run.hero().experience());
        Run paid = run(TestDice.lucky());
        paid.perform(Activity.HELP_VILLAGERS, events::add);
        assertEquals(58, paid.hero().gold());
    }

    @Test
    void restingRecoversThirtyPercent() {
        Run run = run(TestDice.lucky());
        run.hero().lose(50);
        run.perform(Activity.REST, events::add);
        assertEquals(new Recovered(21, 0), events.getLast());
        assertEquals(56, run.hero().hp());
    }

    @Test
    void enoughExperienceReportsEachLevelReached() {
        Run run = run(TestDice.rolling(90));
        for (int i = 0; i < Run.ACTIONS_PER_DAY; i++) {
            run.perform(Activity.PRACTICE, events::add);
        }
        assertEquals(new LevelReached(2), events.getLast());
        assertEquals(2, run.hero().level());
        assertEquals(10, run.hero().experience());
    }

    @Test
    void theTavernCostsTenGoldAndRestoresEverything() {
        Run run = run(TestDice.lucky());
        run.hero().lose(50);
        run.spendNight(Lodging.TAVERN, events::add);
        assertEquals(List.of(new NightSpent(Lodging.TAVERN), new Recovered(35, 0), new DayStarted(2)), events);
        assertEquals(40, run.hero().gold());
        assertEquals(70, run.hero().hp());
    }

    @Test
    void theCampIsFreeAndRestoresFortyPercent() {
        Run run = run(TestDice.lucky());
        run.hero().lose(50);
        run.spendNight(Lodging.CAMP, events::add);
        assertEquals(new Recovered(28, 0), events.get(1));
        assertEquals(50, run.hero().gold());
    }

    @Test
    void theTavernNeedsTenGold() {
        Run run = run(TestDice.lucky());
        for (int night = 0; night < 5; night++) {
            run.spendNight(Lodging.TAVERN, events::add);
        }
        assertFalse(run.canAfford(Lodging.TAVERN));
        assertTrue(run.canAfford(Lodging.CAMP));
        assertThrows(IllegalStateException.class, () -> run.spendNight(Lodging.TAVERN, events::add));
    }

    @Test
    void eachNightStartsANewDayWithAllActions() {
        Run run = run(TestDice.lucky());
        run.perform(Activity.PRACTICE, events::add);
        run.spendNight(Lodging.CAMP, events::add);
        assertEquals(2, run.day());
        assertEquals(3, run.actionsLeft());
    }

    @Test
    void exploringTheForestSpendsTwoActionsAndDrawsTwoEvents() {
        Run run = run(TestDice.rolling(60));
        run.perform(Activity.EXPLORE_FOREST, events::add);
        assertEquals(List.of(drawn(Activity.EXPLORE_FOREST, 1), new GoldGained(25), drawn(Activity.EXPLORE_FOREST, 1), new GoldGained(25)), events);
        assertEquals(1, run.actionsLeft());
        assertEquals(100, run.hero().gold());
    }

    @Test
    void herbsAreSoldForTheirPriceInThisStage() {
        assertEquals(List.of(drawn(Activity.EXPLORE_FOREST, 2), new MaterialsSold(Material.HERB, 2, 8),
                drawn(Activity.EXPLORE_FOREST, 2), new MaterialsSold(Material.HERB, 2, 8)), outcome(Activity.EXPLORE_FOREST, 80));
    }

    @Test
    void thornsHurtButNeverKill() {
        assertEquals(List.of(drawn(Activity.EXPLORE_FOREST, 3), new HealthLost(7), drawn(Activity.EXPLORE_FOREST, 3), new HealthLost(7)),
                outcome(Activity.EXPLORE_FOREST, 95));
        Run run = run(TestDice.rolling(95));
        run.hero().lose(100);
        run.perform(Activity.EXPLORE_FOREST, events::add);
        assertEquals(1, run.hero().hp());
        assertFalse(events.stream().anyMatch(HealthLost.class::isInstance));
    }

    @Test
    void winningAFightPaysGoldMaterialsAndExperience() {
        Run run = run(TestDice.lucky());
        run.perform(Activity.EXPLORE_FOREST, events::add);
        List<GameEvent> firstFight = events.subList(0, 5);
        assertEquals(List.of(drawn(Activity.EXPLORE_FOREST, 0), new BattleEnded(Ending.VICTORY), new GoldGained(10),
                new MaterialsSold(Material.LEATHER, 2, 12), new ExperienceGained(24)), firstFight);
        assertEquals(94, run.hero().gold());
        assertEquals(48, run.hero().experience());
        assertTrue(run.hero().hp() < run.hero().maxHp());
    }

    @Test
    void losingAFightEndsTheRun() {
        Run run = run(TestDice.lucky());
        run.hero().lose(100);
        run.perform(Activity.EXPLORE_FOREST, events::add);
        assertEquals(List.of(drawn(Activity.EXPLORE_FOREST, 0), new BattleEnded(Ending.DEFEAT), new Died(1, 1)), events);
        assertTrue(run.over());
        assertFalse(run.canPerform(Activity.PRACTICE));
        assertThrows(IllegalStateException.class, () -> run.perform(Activity.PRACTICE, events::add));
        assertThrows(IllegalStateException.class, () -> run.spendNight(Lodging.CAMP, events::add));
    }

    @Test
    void fleeingFromTheBanditCostsFifteenGold() {
        Run run = new Run(Hero.start(CharacterClass.WARRIOR), TestDice.script(0, 90, 0), FLEE, BattleLog.silent());
        run.perform(Activity.EXPLORE_FOREST, events::add);
        assertEquals(List.of(new BattleEnded(Ending.ESCAPE), new GoldStolen(15), new BattleEnded(Ending.ESCAPE)),
                events.stream().filter(event -> !(event instanceof EventDrawn)).toList());
        assertEquals(35, run.hero().gold());
    }

    @Test
    void huntsPayABountyOnTopOfTheEnemyReward() {
        Run run = run(TestDice.lucky());
        run.perform(Activity.GUILD_MISSION, events::add);
        assertEquals(List.of(drawn(Activity.GUILD_MISSION, 0), new BattleEnded(Ending.VICTORY), new GoldGained(10),
                new MaterialsSold(Material.LEATHER, 2, 12), new ExperienceGained(24), new BountyPaid(), new GoldGained(25),
                new ExperienceGained(15)), events);
        assertEquals(1, run.actionsLeft());
    }

    @Test
    void deliveriesInvestigationsAndAmbushesNeedNoFight() {
        assertEquals(List.of(drawn(Activity.GUILD_MISSION, 1), new GoldGained(30), new ExperienceGained(10)), outcome(Activity.GUILD_MISSION, 60));
        assertEquals(List.of(drawn(Activity.GUILD_MISSION, 2), new GoldGained(20)), outcome(Activity.GUILD_MISSION, 80));
        assertEquals(List.of(drawn(Activity.GUILD_MISSION, 3), new HealthLost(10)), outcome(Activity.GUILD_MISSION, 90));
    }

    private List<GameEvent> outcome(Activity activity, int roll) {
        List<GameEvent> recorded = new ArrayList<>();
        run(TestDice.rolling(roll)).perform(activity, recorded::add);
        return recorded;
    }

    private static EventDrawn drawn(Activity activity, int index) {
        return new EventDrawn(activity.events().events().get(index));
    }

    private static final Tactic ATTACK = (actor, own, foes) -> new Action.Attack(foes.living().getFirst());

    private static final Tactic FLEE = (actor, own, foes) -> new Action.Flee();

    private static Run run(Dice dice) {
        return new Run(Hero.start(CharacterClass.WARRIOR), dice, ATTACK, BattleLog.silent());
    }
}
