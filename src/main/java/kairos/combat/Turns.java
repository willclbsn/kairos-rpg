package kairos.combat;

public final class Turns {

    private int full;
    private int blinking;

    public Turns(int baseTurns) {
        this.full = baseTurns;
    }

    public int full() {
        return full;
    }

    public int blinking() {
        return blinking;
    }

    public boolean remain() {
        return full + blinking > 0;
    }

    public void spend(Outcome outcome) {
        if (outcome.endsTurn()) {
            full = 0;
            blinking = 0;
        } else if (outcome == Outcome.EXTRA && full > 0) {
            full--;
            blinking++;
        } else if (blinking > 0) {
            blinking--;
        } else {
            full--;
        }
    }
}
