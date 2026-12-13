package kairos.combat;

public record Profile(
        String nameKey,
        Attributes attributes,
        int maxHp,
        int weaponAttack,
        int armorDefense,
        int critBonus,
        int attackPower,
        Affinities affinities) {

    public int physicalAttack() {
        return attributes.strength() + weaponAttack;
    }

    public int defense() {
        return attributes.vitality() + armorDefense;
    }
}
