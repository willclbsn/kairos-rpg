package kairos.combat;

import kairos.support.Fighters;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatantTest {

    @Test
    void startsWithFullHealthFullManaAndNoTp() {
        Combatant mage = new Combatant(Fighters.fighter(Resource.MANA, 40));
        assertEquals(100, mage.hp());
        assertEquals(40, mage.mana());
        assertEquals(0, mage.tp());
    }

    @Test
    void healthStaysBetweenZeroAndTheMaximum() {
        Combatant hero = new Combatant(Fighters.fighter());
        hero.takeDamage(150);
        assertEquals(0, hero.hp());
        assertFalse(hero.alive());
        hero.heal(500);
        assertEquals(100, hero.hp());
        assertTrue(hero.alive());
    }

    @Test
    void manaNeverPassesTheMaximum() {
        Combatant mage = new Combatant(Fighters.fighter(Resource.MANA, 40));
        mage.restoreMana(15);
        assertEquals(40, mage.mana());
    }

    @Test
    void onlyTechniqueUsersGainTp() {
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        Combatant mage = new Combatant(Fighters.fighter(Resource.MANA, 40));
        warrior.gainTp(30);
        mage.gainTp(30);
        assertEquals(30, warrior.tp());
        assertEquals(0, mage.tp());
        warrior.gainTp(500);
        assertEquals(100, warrior.tp());
        warrior.resetTp();
        assertEquals(0, warrior.tp());
    }

    @Test
    void payingASkillSpendsTheRightResource() {
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        Skill technique = new Skill("skill.warrior-1", Resource.TP, 40, DamageType.PHYSICAL, Reach.ONE, 25);
        assertFalse(warrior.canAfford(technique));
        assertThrows(IllegalStateException.class, () -> warrior.pay(technique));
        warrior.gainTp(45);
        warrior.pay(technique);
        assertEquals(5, warrior.tp());
    }

    @Test
    void enemySkillsCostNothing() {
        Combatant enemy = new Combatant(Fighters.target(30));
        Skill free = new Skill("skill.boar-1", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 16);
        assertTrue(enemy.canAfford(free));
        enemy.pay(free);
        assertEquals(0, enemy.mana());
    }
}
