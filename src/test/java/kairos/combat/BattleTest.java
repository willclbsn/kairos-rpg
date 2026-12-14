package kairos.combat;

import kairos.game.Dice;
import kairos.support.Fighters;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;

class BattleTest {

    private final List<BattleEvent> events = new ArrayList<>();

    @Test
    void fasterSideActsFirst() {
        Combatant hero = new Combatant(Fighters.agile(0));
        Combatant enemy = new Combatant(Fighters.agile(5));
        fight(Fighters.heroes(attack(), hero), Fighters.enemies(attack(), enemy), TestDice.steady());
        assertSame(enemy, actors().getFirst());
    }

    @Test
    void heroesActFirstOnATie() {
        Combatant hero = new Combatant(Fighters.agile(5));
        Combatant enemy = new Combatant(Fighters.agile(5));
        fight(Fighters.heroes(attack(), hero), Fighters.enemies(attack(), enemy), TestDice.steady());
        assertSame(hero, actors().getFirst());
    }

    @Test
    void battleIsWonWhenEveryFoeFalls() {
        Combatant hero = new Combatant(Fighters.fighter());
        Combatant enemy = new Combatant(Fighters.target(10));
        BattleResult result = fight(Fighters.heroes(attack(), hero), Fighters.enemies(attack(), enemy), TestDice.steady());
        assertEquals(Ending.VICTORY, result.ending());
        assertEquals(1, result.rounds());
    }

    @Test
    void extraActionLetsTheSameSideActAgain() {
        Combatant hero = new Combatant(Fighters.fighter());
        Combatant enemy = new Combatant(Fighters.target(1000));
        fight(Fighters.heroes(attack(), hero), Fighters.enemies(attack(), enemy), TestDice.lucky());
        List<Combatant> actors = actors();
        assertSame(hero, actors.get(0));
        assertSame(hero, actors.get(1));
        assertSame(enemy, actors.get(2));
    }

    @Test
    void successfulEscapeEndsTheBattle() {
        Combatant hero = new Combatant(Fighters.fighter());
        Combatant enemy = new Combatant(Fighters.target(100));
        BattleResult result = fight(Fighters.heroes(flee(), hero), Fighters.enemies(attack(), enemy), TestDice.lucky());
        assertEquals(Ending.ESCAPE, result.ending());
        assertEquals(1, result.rounds());
    }

    @Test
    void escapingFromABossNeverWorks() {
        Combatant hero = new Combatant(Fighters.fighter());
        Combatant boss = new Combatant(Fighters.target(500));
        BattleResult result = fight(Fighters.heroes(flee(), hero), Fighters.boss(attack(), boss), TestDice.steady());
        assertEquals(Ending.DEFEAT, result.ending());
        assertEquals(5, result.rounds());
        assertEquals(5, events.stream().filter(event -> event instanceof BattleEvent.EscapeFailed).count());
    }

    @Test
    void tpResetsWhenTheBattleEnds() {
        Combatant hero = new Combatant(Fighters.fighter(Resource.TP, 0));
        Combatant enemy = new Combatant(Fighters.target(30));
        fight(Fighters.heroes(attack(), hero), Fighters.enemies(attack(), enemy), TestDice.steady());
        assertEquals(0, hero.tp());
    }

    @Test
    void battleStopsAfterOneHundredRounds() {
        Affinities immune = Fighters.against(Affinity.IMMUNE, DamageType.PHYSICAL);
        Combatant hero = new Combatant(Fighters.target(100, immune));
        Combatant enemy = new Combatant(Fighters.target(100, immune));
        BattleResult result = fight(Fighters.heroes(attack(), hero), Fighters.enemies(attack(), enemy), TestDice.steady());
        assertEquals(Ending.UNFINISHED, result.ending());
        assertEquals(100, result.rounds());
    }

    @Test
    void everyActionComesAfterItsTurns() {
        Combatant hero = new Combatant(Fighters.fighter());
        Combatant enemy = new Combatant(Fighters.target(30));
        fight(Fighters.heroes(attack(), hero), Fighters.enemies(attack(), enemy), TestDice.steady());
        assertInstanceOf(BattleEvent.Started.class, events.get(0));
        assertEquals(1, assertInstanceOf(BattleEvent.RoundStarted.class, events.get(1)).round());
        assertInstanceOf(BattleEvent.PhaseStarted.class, events.get(2));
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i) instanceof BattleEvent.Acted) {
                assertInstanceOf(BattleEvent.TurnsLeft.class, events.get(i - 1));
            }
        }
    }

    private BattleResult fight(Side heroes, Side enemies, Dice dice) {
        return new Battle(heroes, enemies, new Resolver(dice), events::add).fight();
    }

    private List<Combatant> actors() {
        return events.stream()
                .filter(event -> event instanceof BattleEvent.Acted)
                .map(event -> ((BattleEvent.Acted) event).actor())
                .toList();
    }

    private static Tactic attack() {
        return (actor, own, foes) -> new Action.Attack(foes.living().getFirst());
    }

    private static Tactic flee() {
        return (actor, own, foes) -> new Action.Flee();
    }
}
