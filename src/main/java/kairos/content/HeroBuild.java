package kairos.content;

import kairos.combat.Affinities;
import kairos.combat.Attributes;
import kairos.combat.Gear;
import kairos.combat.Profile;
import kairos.combat.Resource;

public record HeroBuild(CharacterClass characterClass, int level, Attributes attributes, Tier weaponTier, Tier armorTier) {

    private static final int BASIC_ATTACK_POWER = 10;

    public HeroBuild(CharacterClass characterClass, int level, Tier weaponTier, Tier armorTier) {
        this(characterClass, level, characterClass.attributesAt(level), weaponTier, armorTier);
    }

    public Profile profile() {
        WeaponFamily weapon = characterClass.weapon();
        Gear gear = new Gear(
                weapon.attack(weaponTier),
                weapon.spellBonus(weaponTier),
                Armor.defense(armorTier),
                weapon.critBonus());
        return new Profile(
                characterClass.nameKey(),
                attributes,
                maxHp(),
                maxMana(),
                characterClass.resource(),
                gear,
                BASIC_ATTACK_POWER,
                Affinities.none(),
                HeroSkill.known(characterClass, level));
    }

    private int maxHp() {
        return 20 + 10 * level + 5 * attributes.vitality();
    }

    private int maxMana() {
        if (characterClass.resource() != Resource.MANA) {
            return 0;
        }
        return 8 + 2 * level + 4 * attributes.magic();
    }
}
