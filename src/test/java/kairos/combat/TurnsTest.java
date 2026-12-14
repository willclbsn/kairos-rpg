package kairos.combat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurnsTest {

    @Test
    void normalActionSpendsAFullTurn() {
        Turns turns = new Turns(2);
        turns.spend(Outcome.NORMAL);
        assertEquals(1, turns.full());
        assertEquals(0, turns.blinking());
        assertTrue(turns.remain());
    }

    @Test
    void extraActionTurnsAFullTurnIntoABlinkingOne() {
        Turns turns = new Turns(1);
        turns.spend(Outcome.EXTRA);
        assertEquals(0, turns.full());
        assertEquals(1, turns.blinking());
        assertTrue(turns.remain());
    }

    @Test
    void blinkingTurnCannotEarnAnotherExtraAction() {
        Turns turns = new Turns(1);
        turns.spend(Outcome.EXTRA);
        turns.spend(Outcome.EXTRA);
        assertFalse(turns.remain());
    }

    @Test
    void eachBaseTurnCanEarnOneExtraAction() {
        Turns turns = new Turns(2);
        int actions = 0;
        while (turns.remain() && actions < 10) {
            turns.spend(Outcome.EXTRA);
            actions++;
        }
        assertEquals(4, actions);
    }

    @Test
    void missImmunityReflectionAndFailedEscapeEndTheWholeTurn() {
        for (Outcome outcome : new Outcome[]{Outcome.MISS, Outcome.NULLIFIED, Outcome.REFLECTED, Outcome.ESCAPE_FAILED}) {
            Turns turns = new Turns(2);
            turns.spend(Outcome.EXTRA);
            turns.spend(outcome);
            assertFalse(turns.remain());
        }
    }
}
