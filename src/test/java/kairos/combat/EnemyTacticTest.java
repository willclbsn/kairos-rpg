package kairos.combat;

import kairos.content.EnemyType;
import kairos.support.Fighters;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyTacticTest {

    private static final int SAMPLES = 20_000;
    private static final double TOLERANCE = 1.5;

    private final EnemyTactic tactic = new EnemyTactic(TestDice.seeded(7));
    private final Side heroes = Fighters.heroes(null, new Combatant(Fighters.fighter()));

    @Test
    void commonEnemiesUseASkillInAboutThirtyPercentOfTheirActions() {
        Side boars = EnemyType.BOAR.group(1, tactic);
        assertEquals(30.0, skillShare(boars, heroes), TOLERANCE);
    }

    @Test
    void bossesUseASkillInAboutHalfOfTheirActions() {
        Skill skill = new Skill("skill.boar-1", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 16);
        Profile profile = Fighters.profile("enemy.boss-1", 160, 0, 0, Resource.NONE, 0, Affinities.none(), List.of(skill));
        Side boss = Fighters.boss(tactic, new Combatant(profile));
        assertEquals(50.0, skillShare(boss, heroes), TOLERANCE);
    }

    @Test
    void enemiesWithoutSkillsOnlyAttack() {
        Side wolves = EnemyType.WOLF.group(3, tactic);
        assertEquals(0.0, skillShare(wolves, heroes), 0.0);
    }

    @Test
    void enemiesOnlyTargetLivingFoes() {
        Combatant fallen = new Combatant(Fighters.fighter());
        Combatant standing = new Combatant(Fighters.fighter());
        fallen.takeDamage(100);
        Side party = Fighters.heroes(null, fallen, standing);
        Side wolves = EnemyType.WOLF.group(1, tactic);
        for (int i = 0; i < 100; i++) {
            Action action = tactic.choose(wolves.living().getFirst(), wolves, party);
            assertTrue(action instanceof Action.Attack);
            assertSame(standing, ((Action.Attack) action).target());
        }
    }

    @Test
    void conditionsAreOnlyTriedOnFoesThatCanCatchThem() {
        Side fungus = holding(Fighters.effect("skill.fungus-1", Reach.ONE, new SkillEffect.Inflict(Condition.POISON, 40)));
        Combatant immune = new Combatant(Fighters.target(100, Affinities.none().immuneTo(Condition.POISON)));
        Combatant poisoned = new Combatant(Fighters.fighter());
        poisoned.afflict(Condition.POISON);
        assertEquals(30.0, skillShare(fungus, heroes), TOLERANCE);
        assertEquals(0.0, skillShare(fungus, Fighters.heroes(null, immune)), 0.0);
        assertEquals(0.0, skillShare(fungus, Fighters.heroes(null, poisoned)), 0.0);
    }

    @Test
    void debuffsAreNotRepeatedWhileTheyLastButCancelBuffs() {
        Side bandit = holding(Fighters.effect("skill.bandit-1", Reach.ONE, new SkillEffect.Shift(Stat.AGILITY, -1)));
        Combatant slowed = new Combatant(Fighters.fighter());
        Combatant hastened = new Combatant(Fighters.fighter());
        slowed.shift(Stat.AGILITY, -1);
        hastened.shift(Stat.AGILITY, 1);
        assertEquals(30.0, skillShare(bandit, heroes), TOLERANCE);
        assertEquals(0.0, skillShare(bandit, Fighters.heroes(null, slowed)), 0.0);
        assertEquals(30.0, skillShare(bandit, Fighters.heroes(null, hastened)), TOLERANCE);
    }

    @Test
    void selfBuffsTargetTheUserAndAreNotRepeatedWhileTheyLast() {
        Skill harden = Fighters.effect("skill.boss-1-2", Reach.SELF, new SkillEffect.Shift(Stat.DEFENSE, 1));
        Combatant boss = new Combatant(Fighters.profile("enemy.boss-1", 160, 0, 0, Resource.NONE, 0, Affinities.none(), List.of(harden)));
        Side side = Fighters.boss(tactic, boss);
        Action action = tactic.choose(boss, side, heroes);
        while (!(action instanceof Action.UseSkill)) {
            action = tactic.choose(boss, side, heroes);
        }
        assertSame(boss, assertInstanceOf(Action.UseSkill.class, action).target());
        boss.shift(Stat.DEFENSE, 1);
        assertEquals(0.0, skillShare(side, heroes), 0.0);
    }

    @Test
    void silencedEnemiesKeepToBlowsAndAttacks() {
        Skill ice = new Skill("skill.specter-1", Resource.NONE, 0, DamageType.ICE, Reach.ONE, 16);
        Skill blow = new Skill("skill.boar-1", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 16);
        Side specter = holding(ice);
        Side boar = holding(blow);
        specter.living().getFirst().afflict(Condition.SILENCE);
        boar.living().getFirst().afflict(Condition.SILENCE);
        assertEquals(0.0, skillShare(specter, heroes), 0.0);
        assertEquals(30.0, skillShare(boar, heroes), TOLERANCE);
    }

    private Side holding(Skill skill) {
        Profile profile = Fighters.profile("enemy.fungus", 30, 0, 0, Resource.NONE, 0, Affinities.none(), List.of(skill));
        return Fighters.enemies(tactic, new Combatant(profile));
    }

    private double skillShare(Side enemies, Side foes) {
        Combatant actor = enemies.living().getFirst();
        int skills = 0;
        for (int i = 0; i < SAMPLES; i++) {
            if (tactic.choose(actor, enemies, foes) instanceof Action.UseSkill) {
                skills++;
            }
        }
        return 100.0 * skills / SAMPLES;
    }
}
