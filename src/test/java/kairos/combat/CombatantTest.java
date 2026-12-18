package kairos.combat;

import kairos.support.Fighters;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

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

    @Test
    void levelsStayBetweenMinusTwoAndPlusTwo() {
        Combatant hero = new Combatant(Fighters.fighter());
        assertEquals(1, hero.shift(Stat.ATTACK, 1));
        assertEquals(2, hero.shift(Stat.ATTACK, 1));
        assertEquals(2, hero.shift(Stat.ATTACK, 1));
        assertFalse(hero.canShift(Stat.ATTACK, 1));
        assertTrue(hero.canShift(Stat.ATTACK, -1));
        assertEquals(-2, hero.shift(Stat.DEFENSE, -3));
        assertEquals(0, hero.level(Stat.AGILITY));
    }

    @Test
    void buffAndDebuffCancelOut() {
        Combatant hero = new Combatant(Fighters.fighter());
        hero.shift(Stat.ATTACK, -1);
        assertEquals(0, hero.shift(Stat.ATTACK, 1));
        assertEquals(0, hero.levelRounds(Stat.ATTACK));
        assertEquals(List.of(), hero.tickLevels());
    }

    @Test
    void levelsLastThreeRoundsAndEachNewShiftRestartsTheCount() {
        Combatant hero = new Combatant(Fighters.fighter());
        hero.shift(Stat.DEFENSE, 1);
        hero.tickLevels();
        hero.tickLevels();
        hero.shift(Stat.DEFENSE, 1);
        assertEquals(3, hero.levelRounds(Stat.DEFENSE));
        assertEquals(List.of(), hero.tickLevels());
        assertEquals(List.of(), hero.tickLevels());
        assertEquals(List.of(Stat.DEFENSE), hero.tickLevels());
        assertEquals(0, hero.level(Stat.DEFENSE));
    }

    @Test
    void eachConditionLastsItsOwnNumberOfRounds() {
        for (Condition condition : Condition.values()) {
            Combatant hero = new Combatant(Fighters.fighter());
            hero.afflict(condition);
            for (int round = 1; round < condition.rounds(); round++) {
                assertEquals(Optional.empty(), hero.tickCondition());
            }
            assertEquals(Optional.of(condition), hero.tickCondition());
            assertEquals(Optional.empty(), hero.condition());
        }
    }

    @Test
    void aNewConditionReplacesTheOldOne() {
        Combatant hero = new Combatant(Fighters.fighter());
        hero.afflict(Condition.POISON);
        hero.tickCondition();
        hero.afflict(Condition.SLEEP);
        assertTrue(hero.has(Condition.SLEEP));
        assertFalse(hero.has(Condition.POISON));
        assertEquals(2, hero.conditionRounds());
    }

    @Test
    void poisonTakesATenthOfTheMaximumHealthAndAtLeastOne() {
        assertEquals(10, new Combatant(Fighters.target(100)).poisonDamage());
        assertEquals(1, new Combatant(Fighters.target(9)).poisonDamage());
    }

    @Test
    void immunitiesComeFromTheAffinities() {
        Combatant rock = new Combatant(Fighters.target(60, Affinities.none().immuneTo(Condition.POISON, Condition.SLEEP)));
        assertTrue(rock.immuneTo(Condition.POISON));
        assertTrue(rock.immuneTo(Condition.SLEEP));
        assertFalse(rock.immuneTo(Condition.PARALYSIS));
    }

    @Test
    void guardAndCounterEndWhenTheNextTurnStartsButFocusStays() {
        Combatant hero = new Combatant(Fighters.fighter());
        hero.assume(Stance.GUARD);
        hero.assume(Stance.COUNTER);
        hero.assume(Stance.FOCUS);
        hero.startTurn();
        assertFalse(hero.holds(Stance.GUARD));
        assertFalse(hero.holds(Stance.COUNTER));
        assertTrue(hero.release(Stance.FOCUS));
        assertFalse(hero.release(Stance.FOCUS));
    }

    @Test
    void leavingTheBattleClearsEverythingTemporary() {
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        warrior.gainTp(50);
        warrior.shift(Stat.ATTACK, 2);
        warrior.afflict(Condition.PARALYSIS);
        warrior.assume(Stance.FOCUS);
        warrior.leaveBattle();
        assertEquals(0, warrior.tp());
        assertEquals(0, warrior.level(Stat.ATTACK));
        assertEquals(Optional.empty(), warrior.condition());
        assertFalse(warrior.holds(Stance.FOCUS));
    }

    @Test
    void fightersCanStartHurtButWithinTheirLimits() {
        Combatant hurt = new Combatant(Fighters.fighter(Resource.MANA, 40), 30, 12);
        assertEquals(30, hurt.hp());
        assertEquals(12, hurt.mana());
        Combatant clamped = new Combatant(Fighters.fighter(Resource.MANA, 40), 500, -3);
        assertEquals(100, clamped.hp());
        assertEquals(0, clamped.mana());
    }
}
