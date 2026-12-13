package kairos.content;

public enum WeaponFamily {
    SWORD(new TierValues(3, 6, 10, 15), 0),
    MACE(new TierValues(3, 6, 10, 15), 0),
    SPEAR(new TierValues(3, 6, 10, 15), 0),
    DAGGER(new TierValues(2, 4, 7, 11), 10),
    STAFF(TierValues.flat(1), 0);

    private final TierValues attack;
    private final int critBonus;

    WeaponFamily(TierValues attack, int critBonus) {
        this.attack = attack;
        this.critBonus = critBonus;
    }

    public int attack(Tier tier) {
        return attack.of(tier);
    }

    public int critBonus() {
        return critBonus;
    }
}
