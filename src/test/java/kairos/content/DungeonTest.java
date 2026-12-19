package kairos.content;

import kairos.game.Dice;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DungeonTest {

    private static final int SAMPLES = 20_000;

    @Test
    void firstDungeonHasThreeEncountersBeforeItsBoss() {
        assertEquals(3, Dungeon.DUNGEON_1.encounters());
        assertEquals(EnemyType.BOSS_1, Dungeon.DUNGEON_1.boss());
    }

    @Test
    void theFirstDungeonIsRecommendedFromLevelFour() {
        assertEquals(4, Dungeon.DUNGEON_1.recommendedLevel());
    }

    @Test
    void theNotesAboutTheFirstBossGoFromTheVaguestToTheClearest() {
        assertEquals(List.of("note.boss-1.thunder", "note.boss-1.twice", "note.boss-1.flash", "note.boss-1.stones"),
                Dungeon.DUNGEON_1.notes());
    }

    @Test
    void encountersFollowTheirWeights() {
        Dice dice = TestDice.seeded(3);
        Map<EnemyType, Integer> counts = new EnumMap<>(EnemyType.class);
        for (int i = 0; i < SAMPLES; i++) {
            counts.merge(Dungeon.DUNGEON_1.rollEncounter(dice), 1, Integer::sum);
        }
        assertEquals(3, counts.size());
        assertEquals(40.0, share(counts, EnemyType.SKELETON), 1.5);
        assertEquals(35.0, share(counts, EnemyType.GOBLIN), 1.5);
        assertEquals(25.0, share(counts, EnemyType.SPECTER), 1.5);
    }

    private static double share(Map<EnemyType, Integer> counts, EnemyType enemy) {
        return 100.0 * counts.getOrDefault(enemy, 0) / SAMPLES;
    }
}
