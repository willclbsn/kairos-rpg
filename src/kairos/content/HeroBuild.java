package kairos.content;

import kairos.combat.Affinities;
import kairos.combat.Attributes;
import kairos.combat.Profile;

public record HeroBuild(CharacterClass characterClass, int level, Tier weaponTier, Tier armorTier) {

    private static final int BASIC_ATTACK_POWER = 10;

    public Profile profile() {
        Attributes attributes = characterClass.attributesAt(level);
        WeaponFamily weapon = characterClass.weapon();
        return new Profile(
                characterClass.nameKey(),
                attributes,
                maxHp(attributes),
                weapon.attack(weaponTier),
                Armor.defense(armorTier),
                weapon.critBonus(),
                BASIC_ATTACK_POWER,
                Affinities.none());
    }

    private int maxHp(Attributes attributes) {
        return 20 + 10 * level + 5 * attributes.vitality();
    }
}
