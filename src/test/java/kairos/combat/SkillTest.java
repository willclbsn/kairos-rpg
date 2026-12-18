package kairos.combat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillTest {

    @Test
    void damageSkillsHaveNoExtraEffect() {
        Skill fire = new Skill("skill.mage-1", Resource.MANA, 4, DamageType.FIRE, Reach.ONE, 14);
        assertSame(SkillEffect.NONE, fire.effect());
        assertTrue(fire.damaging());
    }

    @Test
    void manaSkillsAreMagicAndTechniquesAreNot() {
        Skill focus = new Skill("skill.mage-5", Resource.MANA, 6, DamageType.PHYSICAL, Reach.SELF, 0,
                new SkillEffect.Ready(Stance.FOCUS));
        Skill guard = new Skill("skill.warrior-2", Resource.TP, 30, DamageType.PHYSICAL, Reach.SELF, 0,
                new SkillEffect.Ready(Stance.GUARD));
        assertTrue(focus.magic());
        assertFalse(focus.damaging());
        assertFalse(guard.magic());
    }

    @Test
    void enemyElementsAndConditionsAreMagicButBlowsAndDebuffsAreNot() {
        Skill ice = new Skill("skill.specter-1", Resource.NONE, 0, DamageType.ICE, Reach.ONE, 16);
        Skill sleep = new Skill("skill.specter-2", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 0,
                new SkillEffect.Inflict(Condition.SLEEP, 30));
        Skill charge = new Skill("skill.boar-1", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 16);
        Skill slow = new Skill("skill.bandit-1", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 0,
                new SkillEffect.Shift(Stat.AGILITY, -1));
        assertTrue(ice.magic());
        assertTrue(sleep.magic());
        assertFalse(charge.magic());
        assertFalse(slow.magic());
    }
}
