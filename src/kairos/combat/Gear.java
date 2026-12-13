package kairos.combat;

public record Gear(int weaponAttack, int spellBonus, int armorDefense, int critBonus) {

    public static final Gear NONE = new Gear(0, 0, 0, 0);
}
