package kairos.game;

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
        assertEquals(List.of(), Location.FOREST.activities());
        assertEquals(List.of(), Location.GUILD.activities());
        assertEquals(List.of(), Location.DUNGEON.activities());
    }

    @Test
    void everyActivityCostsOneActionForNow() {
        for (Activity activity : Activity.values()) {
            assertEquals(1, activity.cost(), activity.name());
        }
    }
}
