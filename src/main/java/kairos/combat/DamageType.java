package kairos.combat;

public enum DamageType {
    PHYSICAL(true),
    FIRE(false),
    ICE(false),
    LIGHTNING(false),
    WIND(false);

    private final boolean physical;

    DamageType(boolean physical) {
        this.physical = physical;
    }

    public boolean physical() {
        return physical;
    }
}
