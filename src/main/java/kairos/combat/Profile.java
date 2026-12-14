package kairos.combat;

import java.util.List;

public record Profile(
        String nameKey,
        Attributes attributes,
        int maxHp,
        int maxMana,
        Resource resource,
        Gear gear,
        int attackPower,
        Affinities affinities,
        List<Skill> skills) {

    public Profile {
        skills = List.copyOf(skills);
    }

    public int physicalAttack() {
        return attributes.strength() + gear.weaponAttack();
    }

    public int magicAttack() {
        return attributes.magic() + gear.spellBonus();
    }

    public int attackWith(DamageType type) {
        return type.physical() ? physicalAttack() : magicAttack();
    }

    public int defense() {
        return attributes.vitality() + gear.armorDefense();
    }
}
