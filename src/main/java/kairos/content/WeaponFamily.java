package kairos.content;

import java.util.Locale;

public enum WeaponFamily {
    SWORD(new TierValues(3, 6, 10, 15), TierValues.flat(0), 0),
    MACE(new TierValues(3, 6, 10, 15), TierValues.flat(0), 0),
    SPEAR(new TierValues(3, 6, 10, 15), TierValues.flat(0), 0),
    DAGGER(new TierValues(2, 4, 7, 11), TierValues.flat(0), 10),
    STAFF(TierValues.flat(1), new TierValues(1, 3, 6, 10), 0);

    private final TierValues attack;
    private final TierValues spellBonus;
    private final int critBonus;

    WeaponFamily(TierValues attack, TierValues spellBonus, int critBonus) {
        this.attack = attack;
        this.spellBonus = spellBonus;
        this.critBonus = critBonus;
    }

    public String nameKey() {
        return "weapon." + name().toLowerCase(Locale.ROOT);
    }

    public int attack(Tier tier) {
        return attack.of(tier);
    }

    public int spellBonus(Tier tier) {
        return spellBonus.of(tier);
    }

    public int critBonus() {
        return critBonus;
    }
}
