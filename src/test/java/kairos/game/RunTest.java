package kairos.game;

import kairos.combat.Action;
import kairos.combat.BattleLog;
import kairos.combat.Ending;
import kairos.combat.Tactic;
import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.Dungeon;
import kairos.content.ItemType;
import kairos.content.Material;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.content.WeaponFamily;
import kairos.game.GameEvent.BattleEnded;
import kairos.game.GameEvent.Bought;
import kairos.game.GameEvent.BountyPaid;
import kairos.game.GameEvent.DayStarted;
import kairos.game.GameEvent.Died;
import kairos.game.GameEvent.EquipmentFound;
import kairos.game.GameEvent.Equipped;
import kairos.game.GameEvent.EventDrawn;
import kairos.game.GameEvent.ExperienceGained;
import kairos.game.GameEvent.GoldGained;
import kairos.game.GameEvent.GoldStolen;
import kairos.game.GameEvent.HealthLost;
import kairos.game.GameEvent.ItemFound;
import kairos.game.GameEvent.ItemUsed;
import kairos.game.GameEvent.LevelReached;
import kairos.game.GameEvent.MaterialsSold;
import kairos.game.GameEvent.NightSpent;
import kairos.game.GameEvent.NoRoomForItem;
import kairos.game.GameEvent.NoteTaken;
import kairos.game.GameEvent.NothingNew;
import kairos.game.GameEvent.Recovered;
import kairos.game.GameEvent.Sold;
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
        assertEquals(List.of(drawn(Activity.HELP_VILLAGERS, 2), new NoteTaken("note.boss-1.thunder"), new ExperienceGained(3)),
                outcome(Activity.HELP_VILLAGERS, 85));
        assertEquals(List.of(drawn(Activity.HELP_VILLAGERS, 3), new GoldGained(40), new ExperienceGained(3)),
                outcome(Activity.HELP_VILLAGERS, 95));
    }

    @Test
    void theShopSellsAStoneOnlyWhileItFitsInTheBag() {
        Run run = run(TestDice.lucky());
        Ware lightning = new Ware.Consumable(ItemType.SMALL_LIGHTNING_STONE);
        run.hero().bag().add(ItemType.SMALL_LIGHTNING_STONE.item(), 1);
        run.buy(lightning, 1, events::add);
        assertFalse(run.fits(lightning));
        assertFalse(run.canBuy(lightning));
        assertThrows(IllegalStateException.class, () -> run.buy(lightning, 1, events::add));
        assertTrue(run.canBuy(new Ware.Consumable(ItemType.SMALL_FIRE_STONE)));
        assertTrue(run.fits(new Ware.Gear(new Armor(Tier.AVERAGE))));
    }

    @Test
    void aFoundStoneThatDoesNotFitInTheBagTurnsIntoItsSalePrice() {
        Run run = run(TestDice.lucky());
        EventTable chest = new EventTable(new Event(1, "event.dungeon-chest", new Effect.Find(ItemType.SMALL_LIGHTNING_STONE)));
        for (int found = 0; found < 3; found++) {
            run.drawEvent(chest, Location.DUNGEON, events::add);
        }
        assertEquals(2, run.hero().bag().count(ItemType.SMALL_LIGHTNING_STONE.item()));
        assertEquals(62, run.hero().gold());
        assertEquals(new NoRoomForItem(ItemType.SMALL_LIGHTNING_STONE.item(), 12), events.getLast());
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
    void theCampIsFreeAndRestoresTenPercent() {
        Run run = run(TestDice.lucky());
        run.hero().lose(50);
        run.spendNight(Lodging.CAMP, events::add);
        assertEquals(new Recovered(7, 0), events.get(1));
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
        assertEquals(List.of(drawn(Activity.GUILD_MISSION, 2), new NoteTaken("note.boss-1.thunder"), new GoldGained(20)),
                outcome(Activity.GUILD_MISSION, 80));
        assertEquals(List.of(drawn(Activity.GUILD_MISSION, 3), new HealthLost(10)), outcome(Activity.GUILD_MISSION, 90));
    }

    @Test
    void eachClueAddsTheNextNoteUntilThereIsNothingNew() {
        Run run = run(TestDice.rolling(85));
        for (int clue = 0; clue < 5; clue++) {
            if (run.actionsLeft() == 0) {
                run.spendNight(Lodging.CAMP, GameLog.silent());
            }
            run.perform(Activity.HELP_VILLAGERS, events::add);
        }
        assertEquals(List.of(new NoteTaken("note.boss-1.thunder"), new NoteTaken("note.boss-1.twice"),
                new NoteTaken("note.boss-1.flash"), new NoteTaken("note.boss-1.stones"), new NothingNew()),
                events.stream().filter(event -> event instanceof NoteTaken || event instanceof NothingNew).toList());
        assertEquals(Dungeon.DUNGEON_1.notes(), run.hero().notes());
    }

    @Test
    void banditsSometimesLeaveTheirDagger() {
        Run run = run(TestDice.script(0, 90, 0));
        run.perform(Activity.EXPLORE_FOREST, events::add);
        Weapon dagger = new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE);
        assertTrue(events.contains(new EquipmentFound(dagger)));
        assertEquals(List.of(dagger), run.hero().stash());
    }

    @Test
    void buyingSpendsGoldButNoActions() {
        Run run = run(TestDice.lucky());
        Ware potion = new Ware.Consumable(ItemType.SMALL_HEALTH_POTION);
        run.buy(potion, 1, events::add);
        assertEquals(List.of(new Bought(potion, 1, 15)), events);
        assertEquals(35, run.hero().gold());
        assertEquals(3, run.hero().bag().count(ItemType.SMALL_HEALTH_POTION.item()));
        assertEquals(4, run.shop().left(potion));
        assertEquals(3, run.actionsLeft());
    }

    @Test
    void boughtGearWaitsInTheStashUntilEquipped() {
        Run run = run(TestDice.lucky());
        run.hero().earn(30);
        Armor average = new Armor(Tier.AVERAGE);
        run.buy(new Ware.Gear(average), 1, events::add);
        assertEquals(List.of(average), run.hero().stash());
        assertEquals(new Armor(Tier.POOR), run.hero().armor());
        run.equip(average, events::add);
        assertEquals(new Equipped(average), events.getLast());
        assertEquals(average, run.hero().armor());
        assertEquals(List.of(new Armor(Tier.POOR)), run.hero().stash());
    }

    @Test
    void theShopRefusesWhatIsTooExpensiveOrSoldOutUntilTheNextDay() {
        Run run = run(TestDice.lucky());
        Ware large = new Ware.Consumable(ItemType.LARGE_HEALTH_POTION);
        assertFalse(run.canBuy(large));
        run.hero().earn(200);
        run.buy(large, 1, events::add);
        assertFalse(run.canBuy(large));
        assertThrows(IllegalStateException.class, () -> run.buy(large, 1, events::add));
        run.spendNight(Lodging.CAMP, events::add);
        assertTrue(run.canBuy(large));
    }

    @Test
    void goodGearWaitsForLevelFive() {
        Run run = run(TestDice.lucky());
        run.hero().earn(500);
        Ware sword = new Ware.Gear(new Weapon(WeaponFamily.SWORD, Tier.GOOD));
        assertFalse(run.canBuy(sword));
        run.hero().gainExperience(320);
        assertEquals(5, run.hero().level());
        assertTrue(run.canBuy(sword));
    }

    @Test
    void sellingPaysHalfThePrice() {
        Run run = run(TestDice.lucky());
        Weapon dagger = new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE);
        run.hero().store(dagger);
        Ware potion = new Ware.Consumable(ItemType.SMALL_HEALTH_POTION);
        Ware gear = new Ware.Gear(dagger);
        assertEquals(List.of(potion, gear), run.belongings());
        assertEquals(2, run.owned(potion));
        run.sell(potion, 1, events::add);
        run.sell(gear, 1, events::add);
        assertEquals(List.of(new Sold(potion, 1, 7), new Sold(gear, 1, 45)), events);
        assertEquals(102, run.hero().gold());
        assertEquals(List.of(potion), run.belongings());
        assertEquals(1, run.owned(potion));
    }

    @Test
    void greatGearAndWhatTheHeroLacksCannotBeSold() {
        Run run = run(TestDice.lucky());
        Weapon mace = new Weapon(WeaponFamily.MACE, Tier.GREAT);
        run.hero().store(mace);
        assertFalse(run.canSell(new Ware.Gear(mace)));
        assertFalse(run.canSell(new Ware.Consumable(ItemType.ANTIDOTE)));
        assertThrows(IllegalStateException.class, () -> run.sell(new Ware.Gear(mace), 1, events::add));
    }

    @Test
    void theShopSellsAsManyUnitsAsTheStockTheGoldAndTheBagAllow() {
        Run run = run(TestDice.lucky());
        Ware potion = new Ware.Consumable(ItemType.SMALL_HEALTH_POTION);
        Ware lightning = new Ware.Consumable(ItemType.SMALL_LIGHTNING_STONE);
        assertEquals(3, run.buyable(potion));
        assertEquals(2, run.buyable(lightning));
        assertEquals(0, run.buyable(new Ware.Consumable(ItemType.LARGE_HEALTH_POTION)));
        run.hero().bag().add(ItemType.SMALL_LIGHTNING_STONE.item(), 1);
        assertEquals(1, run.buyable(lightning));
        assertThrows(IllegalStateException.class, () -> run.buy(potion, 4, events::add));
        assertThrows(IllegalStateException.class, () -> run.buy(potion, 0, events::add));
        run.buy(potion, 3, events::add);
        assertEquals(List.of(new Bought(potion, 3, 45)), events);
        assertEquals(5, run.hero().gold());
        assertEquals(5, run.hero().bag().count(ItemType.SMALL_HEALTH_POTION.item()));
        assertEquals(2, run.shop().left(potion));
    }

    @Test
    void severalUnitsCanBeSoldAtOnce() {
        Run run = run(TestDice.lucky());
        Ware potion = new Ware.Consumable(ItemType.SMALL_HEALTH_POTION);
        assertThrows(IllegalStateException.class, () -> run.sell(potion, 3, events::add));
        run.sell(potion, 2, events::add);
        assertEquals(List.of(new Sold(potion, 2, 14)), events);
        assertEquals(64, run.hero().gold());
        assertEquals(List.of(), run.belongings());
    }

    @Test
    void potionsCanBeDrunkBetweenFights() {
        Run run = run(TestDice.lucky());
        run.hero().lose(50);
        run.use(ItemType.SMALL_HEALTH_POTION.item(), events::add);
        assertEquals(List.of(new ItemUsed(ItemType.SMALL_HEALTH_POTION.item()), new Recovered(30, 0)), events);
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
