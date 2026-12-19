package kairos.game;

import kairos.content.Dungeon;
import kairos.content.Encounter;
import kairos.content.EnemyType;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ActivityTest {

    @Test
    void everyEventTableAddsUpToOneHundred() {
        for (Activity activity : Activity.values()) {
            assertEquals(100, activity.events().totalWeight(), activity.name());
        }
    }

    @Test
    void eachPlaceOffersItsOwnActivities() {
        assertEquals(List.of(Activity.HELP_VILLAGERS), Location.VILLAGE.activities());
        assertEquals(List.of(Activity.PRACTICE), Location.TRAINING_GROUND.activities());
        assertEquals(List.of(Activity.REST), Location.TAVERN.activities());
        assertEquals(List.of(Activity.EXPLORE_FOREST), Location.FOREST.activities());
        assertEquals(List.of(Activity.GUILD_MISSION), Location.GUILD.activities());
        assertEquals(List.of(), Location.DUNGEON.activities());
    }

    @Test
    void theForestAndTheGuildTakeTwoActionsAndOnlyTheForestDrawsTwice() {
        for (Activity activity : List.of(Activity.PRACTICE, Activity.HELP_VILLAGERS, Activity.REST)) {
            assertEquals(1, activity.cost(), activity.name());
            assertEquals(1, activity.draws(), activity.name());
        }
        assertEquals(2, Activity.EXPLORE_FOREST.cost());
        assertEquals(2, Activity.EXPLORE_FOREST.draws());
        assertEquals(2, Activity.GUILD_MISSION.cost());
        assertEquals(1, Activity.GUILD_MISSION.draws());
    }

    @Test
    void rumorsAndInvestigationsBringClues() {
        assertEquals(new Event(10, "event.help-rumor", new Effect.Clue(), new Effect.Experience(3, 3)),
                Activity.HELP_VILLAGERS.events().events().get(2));
        assertEquals(new Event(10, "event.guild-investigation", new Effect.Clue(), new Effect.Coins(20, 20)),
                Activity.GUILD_MISSION.events().events().get(2));
    }

    @Test
    void theDungeonsAreEnteredFromTheDungeonOnly() {
        assertEquals(List.of(Dungeon.DUNGEON_1), Location.DUNGEON.dungeons());
        for (Location location : Location.values()) {
            if (location != Location.DUNGEON) {
                assertEquals(List.of(), location.dungeons(), location.name());
            }
        }
    }

    @Test
    void onlyTheForestHasEnemiesForNow() {
        assertEquals(List.of(Location.FOREST), Location.huntingGrounds());
        assertEquals(100, Location.FOREST.encounters().stream().mapToInt(Encounter::weight).sum());
        assertEquals(EnemyType.WOLF, Location.FOREST.rollEnemy(TestDice.rolling(34)));
        assertEquals(EnemyType.BANDIT, Location.FOREST.rollEnemy(TestDice.rolling(85)));
    }
}
