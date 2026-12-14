package kairos.combat;

import kairos.content.EnemyType;
import kairos.support.Fighters;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        assertEquals(30.0, skillShare(boars), TOLERANCE);
    }

    @Test
    void bossesUseASkillInAboutHalfOfTheirActions() {
        Skill skill = new Skill("skill.boar-1", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 16);
        Profile profile = Fighters.profile("enemy.boss-1", 160, 0, 0, Resource.NONE, 0, Affinities.none(), List.of(skill));
        Side boss = Fighters.boss(tactic, new Combatant(profile));
        assertEquals(50.0, skillShare(boss), TOLERANCE);
    }

    @Test
    void enemiesWithoutSkillsOnlyAttack() {
        Side wolves = EnemyType.WOLF.group(3, tactic);
        assertEquals(0.0, skillShare(wolves), 0.0);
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

    private double skillShare(Side enemies) {
        Combatant actor = enemies.living().getFirst();
        int skills = 0;
        for (int i = 0; i < SAMPLES; i++) {
            if (tactic.choose(actor, enemies, heroes) instanceof Action.UseSkill) {
                skills++;
            }
        }
        return 100.0 * skills / SAMPLES;
    }
}
