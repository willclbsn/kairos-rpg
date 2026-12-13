package kairos.content;

import kairos.combat.Attributes;

public enum CharacterClass {
    WARRIOR(new Attributes(6, 2, 8, 4, 4), new Attributes(1, 0, 2, 0, 0), WeaponFamily.SWORD),
    MAGE(new Attributes(2, 9, 4, 5, 4), new Attributes(0, 2, 1, 0, 0), WeaponFamily.STAFF),
    ASSASSIN(new Attributes(8, 2, 3, 8, 3), new Attributes(1, 0, 0, 1, 1), WeaponFamily.DAGGER),
    WARLOCK(new Attributes(2, 7, 3, 4, 8), new Attributes(0, 1, 0, 0, 2), WeaponFamily.STAFF);

    private final Attributes base;
    private final Attributes growth;
    private final WeaponFamily weapon;

    CharacterClass(Attributes base, Attributes growth, WeaponFamily weapon) {
        this.base = base;
        this.growth = growth;
        this.weapon = weapon;
    }

    public String nameKey() {
        return "class." + name().toLowerCase();
    }

    public Attributes attributesAt(int level) {
        return base.plus(growth.times(level - 1));
    }

    public WeaponFamily weapon() {
        return weapon;
    }
}
