package kairos.content;

import kairos.combat.Attributes;
import kairos.combat.Resource;

import java.util.Locale;

public enum CharacterClass {
    WARRIOR(new Attributes(6, 2, 8, 4, 4), new Attributes(1, 0, 2, 0, 0), WeaponFamily.SWORD, Resource.TP),
    MAGE(new Attributes(2, 9, 4, 5, 4), new Attributes(0, 2, 1, 0, 0), WeaponFamily.STAFF, Resource.MANA),
    ASSASSIN(new Attributes(8, 2, 3, 8, 3), new Attributes(1, 0, 0, 1, 1), WeaponFamily.DAGGER, Resource.TP),
    WARLOCK(new Attributes(2, 7, 3, 4, 8), new Attributes(0, 1, 0, 0, 2), WeaponFamily.STAFF, Resource.MANA);

    private final Attributes base;
    private final Attributes growth;
    private final WeaponFamily weapon;
    private final Resource resource;

    CharacterClass(Attributes base, Attributes growth, WeaponFamily weapon, Resource resource) {
        this.base = base;
        this.growth = growth;
        this.weapon = weapon;
        this.resource = resource;
    }

    public String nameKey() {
        return "class." + name().toLowerCase(Locale.ROOT);
    }

    public Attributes attributesAt(int level) {
        return base.plus(growth.times(level - 1));
    }

    public Attributes growth() {
        return growth;
    }

    public WeaponFamily weapon() {
        return weapon;
    }

    public Resource resource() {
        return resource;
    }
}
