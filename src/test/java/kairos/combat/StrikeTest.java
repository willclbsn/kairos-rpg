package kairos.combat;

import kairos.support.Fighters;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrikeTest {

    private final List<BattleEvent> events = new ArrayList<>();
    private final Combatant attacker = new Combatant(Fighters.fighter());

    @Test
    void hitDealsPowerTimesAttackOverDefensePlusTen() {
        Combatant target = new Combatant(Fighters.target(100));
        Outcome outcome = new Strike(TestDice.steady()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(Outcome.NORMAL, outcome);
        assertEquals(90, target.hp());
    }

    @Test
    void criticalHitDealsHalfMoreAndGivesAnExtraAction() {
        Combatant target = new Combatant(Fighters.target(100));
        Outcome outcome = new Strike(TestDice.lucky()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(Outcome.EXTRA, outcome);
        assertEquals(85, target.hp());
        assertTrue(assertInstanceOf(BattleEvent.Damaged.class, events.getFirst()).critical());
    }

    @Test
    void spellsNeverLandCriticalHits() {
        Combatant target = new Combatant(Fighters.target(100));
        Outcome outcome = new Strike(TestDice.lucky()).hit(attacker, target, DamageType.FIRE, 10, 0, events::add);
        assertEquals(Outcome.NORMAL, outcome);
        assertEquals(90, target.hp());
    }

    @Test
    void weaknessDealsHalfMoreAndGivesAnExtraAction() {
        Combatant target = new Combatant(Fighters.target(100, Fighters.against(Affinity.WEAK, DamageType.FIRE)));
        Outcome outcome = new Strike(TestDice.steady()).hit(attacker, target, DamageType.FIRE, 10, 0, events::add);
        assertEquals(Outcome.EXTRA, outcome);
        assertEquals(85, target.hp());
    }

    @Test
    void resistanceHalvesTheDamage() {
        Combatant target = new Combatant(Fighters.target(100, Fighters.against(Affinity.RESIST, DamageType.ICE)));
        Outcome outcome = new Strike(TestDice.steady()).hit(attacker, target, DamageType.ICE, 10, 0, events::add);
        assertEquals(Outcome.NORMAL, outcome);
        assertEquals(95, target.hp());
    }

    @Test
    void immunityNullifiesTheHit() {
        Combatant target = new Combatant(Fighters.target(100, Fighters.against(Affinity.IMMUNE, DamageType.PHYSICAL)));
        Outcome outcome = new Strike(TestDice.steady()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(Outcome.NULLIFIED, outcome);
        assertEquals(100, target.hp());
    }

    @Test
    void reflectionSendsTheDamageBackToTheAttacker() {
        Combatant target = new Combatant(Fighters.target(100, Fighters.against(Affinity.REFLECT, DamageType.WIND)));
        Outcome outcome = new Strike(TestDice.steady()).hit(attacker, target, DamageType.WIND, 10, 0, events::add);
        assertEquals(Outcome.REFLECTED, outcome);
        assertEquals(100, target.hp());
        assertEquals(90, attacker.hp());
    }

    @Test
    void missDealsNoDamage() {
        Combatant target = new Combatant(Fighters.target(100));
        Outcome outcome = new Strike(TestDice.unlucky()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(Outcome.MISS, outcome);
        assertEquals(100, target.hp());
        assertInstanceOf(BattleEvent.Missed.class, events.getFirst());
    }

    @Test
    void everyHitDealsAtLeastOneDamage() {
        Combatant target = new Combatant(Fighters.armored(1000));
        new Strike(TestDice.steady()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(99, target.hp());
    }

    @Test
    void accuracyNeverDropsBelowFiftyPercent() {
        Combatant slow = new Combatant(Fighters.agile(0));
        Combatant fast = new Combatant(Fighters.agile(30));
        assertEquals(Outcome.NORMAL, new Strike(TestDice.rolling(49)).hit(slow, fast, DamageType.PHYSICAL, 10, 0, events::add));
        assertEquals(Outcome.MISS, new Strike(TestDice.rolling(50)).hit(slow, fast, DamageType.PHYSICAL, 10, 0, events::add));
    }

    @Test
    void accuracyNeverRisesAboveNinetyNinePercent() {
        Combatant fast = new Combatant(Fighters.agile(30));
        Combatant slow = new Combatant(Fighters.agile(0));
        assertEquals(Outcome.NORMAL, new Strike(TestDice.rolling(98)).hit(fast, slow, DamageType.PHYSICAL, 10, 0, events::add));
        assertEquals(Outcome.MISS, new Strike(TestDice.rolling(99)).hit(fast, slow, DamageType.PHYSICAL, 10, 0, events::add));
    }

    @Test
    void packBonusRaisesTheAttack() {
        Combatant target = new Combatant(Fighters.target(100));
        new Strike(TestDice.steady()).hit(attacker, target, DamageType.PHYSICAL, 10, 20, events::add);
        assertEquals(88, target.hp());
    }

    @Test
    void techniqueUsersGainTpWhenHit() {
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        new Strike(TestDice.steady()).hit(attacker, warrior, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(10, warrior.tp());
    }

    @Test
    void stonesAlwaysHitForFixedDamage() {
        Combatant target = new Combatant(Fighters.target(100));
        Outcome outcome = new Strike(TestDice.unlucky()).blast(attacker, target, DamageType.ICE, 30, events::add);
        assertEquals(Outcome.NORMAL, outcome);
        assertEquals(70, target.hp());
    }

    @Test
    void stoneOnAWeaknessGivesAnExtraAction() {
        Combatant target = new Combatant(Fighters.target(100, Fighters.against(Affinity.WEAK, DamageType.FIRE)));
        Outcome outcome = new Strike(TestDice.unlucky()).blast(attacker, target, DamageType.FIRE, 30, events::add);
        assertEquals(Outcome.EXTRA, outcome);
        assertEquals(55, target.hp());
    }

    @Test
    void fallIsReportedWhenHealthReachesZero() {
        Combatant target = new Combatant(Fighters.target(5));
        new Strike(TestDice.steady()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(0, target.hp());
        assertInstanceOf(BattleEvent.Fell.class, events.getLast());
    }

    @Test
    void eachAttackLevelAddsAQuarterOfTheDamage() {
        Combatant target = new Combatant(Fighters.target(100));
        attacker.shift(Stat.ATTACK, 2);
        new Strike(TestDice.steady()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(85, target.hp());
    }

    @Test
    void eachDefenseLevelOfTheTargetTakesAQuarterOff() {
        Combatant sturdy = new Combatant(Fighters.target(100));
        Combatant exposed = new Combatant(Fighters.target(100));
        sturdy.shift(Stat.DEFENSE, 2);
        exposed.shift(Stat.DEFENSE, -2);
        Strike strike = new Strike(TestDice.steady());
        strike.hit(attacker, sturdy, DamageType.PHYSICAL, 10, 0, events::add);
        strike.hit(attacker, exposed, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(95, sturdy.hp());
        assertEquals(85, exposed.hp());
    }

    @Test
    void guardHalvesTheDamage() {
        Combatant target = new Combatant(Fighters.target(100));
        target.assume(Stance.GUARD);
        new Strike(TestDice.steady()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(95, target.hp());
    }

    @Test
    void sleepingTargetsAreAlwaysHitCriticallyAndWakeUp() {
        Combatant target = new Combatant(Fighters.target(100));
        target.afflict(Condition.SLEEP);
        Outcome outcome = new Strike(TestDice.unlucky()).hit(attacker, target, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(Outcome.EXTRA, outcome);
        assertEquals(85, target.hp());
        assertTrue(assertInstanceOf(BattleEvent.Damaged.class, events.getFirst()).critical());
        assertEquals(new BattleEvent.Recovered(target, Condition.SLEEP), events.get(1));
        assertFalse(target.has(Condition.SLEEP));
    }

    @Test
    void spellsWakeSleepersWithoutCriticalHits() {
        Combatant target = new Combatant(Fighters.target(100));
        target.afflict(Condition.SLEEP);
        Outcome outcome = new Strike(TestDice.unlucky()).hit(attacker, target, DamageType.FIRE, 10, 0, events::add);
        assertEquals(Outcome.NORMAL, outcome);
        assertEquals(90, target.hp());
        assertFalse(target.has(Condition.SLEEP));
    }

    @Test
    void eachAgilityLevelMovesTheHitChanceByTenPoints() {
        Combatant slow = new Combatant(Fighters.agile(0));
        Combatant fast = new Combatant(Fighters.agile(30));
        Strike strike = new Strike(TestDice.steady());
        slow.shift(Stat.AGILITY, 2);
        assertEquals(55, strike.hitChance(slow, fast, 0));
        fast.shift(Stat.AGILITY, 1);
        assertEquals(50, strike.hitChance(slow, fast, 0));
    }

    @Test
    void counterAnswersPhysicalHitsWithAPowerTwentyBlow() {
        Combatant defender = new Combatant(Fighters.fighter());
        defender.assume(Stance.COUNTER);
        new Strike(TestDice.steady()).hit(attacker, defender, DamageType.PHYSICAL, 10, 0, events::add);
        assertEquals(90, defender.hp());
        assertEquals(80, attacker.hp());
        assertEquals(new BattleEvent.Countered(defender, attacker), events.get(1));
    }

    @Test
    void counterIgnoresSpells() {
        Combatant defender = new Combatant(Fighters.fighter());
        defender.assume(Stance.COUNTER);
        new Strike(TestDice.steady()).hit(attacker, defender, DamageType.FIRE, 10, 0, events::add);
        assertEquals(100, attacker.hp());
        assertEquals(1, events.size());
    }

    @Test
    void multiplierScalesTheDamage() {
        Combatant target = new Combatant(Fighters.target(100));
        new Strike(TestDice.steady()).hit(attacker, target, DamageType.FIRE, 10, 0, 2.0, events::add);
        assertEquals(80, target.hp());
    }
}
