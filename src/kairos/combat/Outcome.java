package kairos.combat;

public enum Outcome {
    NORMAL,
    EXTRA,
    MISS,
    NULLIFIED,
    REFLECTED;

    public boolean endsTurn() {
        return this == MISS || this == NULLIFIED || this == REFLECTED;
    }
}
