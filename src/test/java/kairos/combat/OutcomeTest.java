package kairos.combat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutcomeTest {

    @Test
    void worseKeepsTheMoreSevereResult() {
        assertEquals(Outcome.NORMAL, Outcome.EXTRA.worse(Outcome.NORMAL));
        assertEquals(Outcome.MISS, Outcome.NORMAL.worse(Outcome.MISS));
        assertEquals(Outcome.MISS, Outcome.MISS.worse(Outcome.EXTRA));
        assertEquals(Outcome.REFLECTED, Outcome.NULLIFIED.worse(Outcome.REFLECTED));
    }

    @Test
    void onlyExtraAndNormalKeepTheTurnGoing() {
        assertFalse(Outcome.EXTRA.endsTurn());
        assertFalse(Outcome.NORMAL.endsTurn());
        assertTrue(Outcome.MISS.endsTurn());
        assertTrue(Outcome.NULLIFIED.endsTurn());
        assertTrue(Outcome.REFLECTED.endsTurn());
        assertTrue(Outcome.ESCAPE_FAILED.endsTurn());
        assertTrue(Outcome.ESCAPED.endsTurn());
    }
}
