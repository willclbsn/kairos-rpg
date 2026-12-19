package kairos.content;

import kairos.combat.Affinities;
import kairos.combat.Affinity;
import kairos.combat.Condition;
import kairos.combat.DamageType;
import kairos.combat.Profile;
import kairos.combat.Reach;
import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.combat.SkillEffect;
import kairos.combat.Stat;
import kairos.game.Dice;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.List;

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

    @Test
    void statusSkillsDealNoDamage() {
        assertEquals(new SkillEffect.Inflict(Condition.POISON, 40), skill(EnemyType.FUNGUS, 0).effect());
        assertEquals(new SkillEffect.Shift(Stat.AGILITY, -1), skill(EnemyType.BANDIT, 0).effect());
        assertEquals(new SkillEffect.Inflict(Condition.SLEEP, 30), skill(EnemyType.SPECTER, 1).effect());
        assertEquals(new SkillEffect.Shift(Stat.ATTACK, -1), skill(EnemyType.BOSS_1, 0).effect());
        Skill harden = skill(EnemyType.BOSS_1, 1);
        assertEquals(new SkillEffect.Shift(Stat.DEFENSE, 1), harden.effect());
        assertEquals(Reach.SELF, harden.reach());
        assertFalse(harden.damaging());
        assertTrue(skill(EnemyType.SPECTER, 1).magic());
        assertFalse(skill(EnemyType.BANDIT, 0).magic());
    }

    @Test
    void theFirstBossIsWeakToLightningAndNotToFire() {
        Affinities affinities = EnemyType.BOSS_1.profile().affinities();
        assertEquals(Affinity.WEAK, affinities.against(DamageType.LIGHTNING));
        assertEquals(Affinity.NEUTRAL, affinities.against(DamageType.FIRE));
        assertEquals(Affinity.NEUTRAL, affinities.against(DamageType.PHYSICAL));
    }

    @Test
    void someEnemiesShrugOffConditions() {
        assertTrue(immune(EnemyType.FUNGUS, Condition.POISON));
        assertFalse(immune(EnemyType.FUNGUS, Condition.SLEEP));
        assertTrue(immune(EnemyType.SKELETON, Condition.POISON));
        assertTrue(immune(EnemyType.SKELETON, Condition.SLEEP));
        assertTrue(immune(EnemyType.LIVING_ROCK, Condition.SLEEP));
        assertTrue(immune(EnemyType.BOSS_1, Condition.SLEEP));
        assertFalse(immune(EnemyType.BOSS_1, Condition.POISON));
        assertFalse(immune(EnemyType.WOLF, Condition.POISON));
    }

    @Test
    void victoriesPayTheBestiaryRewards() {
        assertEquals(new Reward(12, 5, new Drop(Material.LEATHER, 30)), EnemyType.WOLF.reward());
        assertEquals(new Reward(14, 4, new Drop(Material.HERB, 35)), EnemyType.FUNGUS.reward());
        assertEquals(new Reward(40, 12, new Drop(Material.ORE, 60)), EnemyType.LIVING_ROCK.reward());
        assertEquals(new Reward(24, 5), EnemyType.SPECTER.reward());
        assertEquals(150, EnemyType.BOSS_1.reward().experience());
        assertEquals(80, EnemyType.BOSS_1.reward().gold());
    }

    @Test
    void banditsAndGoblinsMayLeaveAnAverageWeapon() {
        assertEquals(List.of(new Drop(new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE), 5)), EnemyType.BANDIT.reward().drops());
        assertEquals(List.of(new Drop(new Weapon(WeaponFamily.SPEAR, Tier.AVERAGE), 5)), EnemyType.GOBLIN.reward().drops());
        assertEquals(List.of(), EnemyType.BOSS_1.reward().drops());
    }

    @Test
    void onlyTheBanditStealsFromThoseWhoFlee() {
        assertEquals(15, EnemyType.BANDIT.reward().theft());
        for (EnemyType type : EnemyType.values()) {
            if (type != EnemyType.BANDIT) {
                assertEquals(0, type.reward().theft(), type.name());
            }
        }
    }

    private static Skill skill(EnemyType type, int index) {
        return type.profile().skills().get(index);
    }

    private static boolean immune(EnemyType type, Condition condition) {
        Profile profile = type.profile();
        return profile.affinities().immune(condition);
    }
}
