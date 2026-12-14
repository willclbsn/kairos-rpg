package kairos.combat;

public enum Affinity {
    NEUTRAL(1.0),
    WEAK(1.5),
    RESIST(0.5),
    IMMUNE(0.0),
    REFLECT(1.0);

    private final double multiplier;

    Affinity(double multiplier) {
        this.multiplier = multiplier;
    }

    public double multiplier() {
        return multiplier;
    }

    public boolean blocks() {
        return this == IMMUNE || this == REFLECT;
    }
}
