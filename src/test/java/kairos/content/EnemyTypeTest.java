package kairos.content;

import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.game.Dice;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyTypeTest {

    private static final int SAMPLES = 20_000;

    @Test
    void packsComeInGroupsOfTwoOrThreeWithTheSameChance() {
        Dice dice = TestDice.seeded(11);
        int pairs = 0;
        for (int i = 0; i < SAMPLES; i++) {
            int size = EnemyType.GOBLIN.rollGroupSize(dice);
            assertTrue(size == 2 || size == 3);
            if (size == 2) {
                pairs++;
            }
        }
        assertEquals(50.0, 100.0 * pairs / SAMPLES, 1.5);
    }

    @Test
    void otherEnemiesComeAlone() {
        Dice dice = TestDice.seeded(11);
        assertEquals(1, EnemyType.BOAR.rollGroupSize(dice));
        assertEquals(1, EnemyType.SKELETON.rollGroupSize(dice));
        assertEquals(1, EnemyType.BOSS_1.rollGroupSize(dice));
    }

    @Test
    void bossesHaveTwoTurns() {
        Side boss = EnemyType.BOSS_1.group(1, null);
        assertEquals(2, boss.baseTurns());
        assertTrue(boss.boss());
        assertFalse(EnemyType.WOLF.group(3, null).boss());
    }

    @Test
    void packsGainTenPercentPerExtraLivingMember() {
        assertEquals(20, EnemyType.WOLF.group(3, null).packBonus());
        assertEquals(10, EnemyType.WOLF.group(2, null).packBonus());
        assertEquals(0, EnemyType.SKELETON.group(1, null).packBonus());
    }

    @Test
    void enemySkillsAreFree() {
        Skill charge = EnemyType.BOAR.profile().skills().getFirst();
        assertEquals(Resource.NONE, charge.resource());
        assertEquals(0, charge.cost());
        assertEquals(16, charge.power());
    }

    @Test
    void enemiesUseNoEquipmentNorMana() {
        assertEquals(0, EnemyType.SPECTER.profile().maxMana());
        assertEquals(11, EnemyType.SPECTER.profile().magicAttack());
        assertEquals(4, EnemyType.SPECTER.profile().defense());
    }
}
