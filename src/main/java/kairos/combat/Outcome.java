package kairos.combat;

public enum Outcome {
    EXTRA,
    NORMAL,
    MISS,
    NULLIFIED,
    REFLECTED,
    ESCAPE_FAILED,
    ESCAPED;

    public boolean endsTurn() {
        return this != EXTRA && this != NORMAL;
    }

    public Outcome worse(Outcome other) {
        return other.compareTo(this) > 0 ? other : this;
    }
}
