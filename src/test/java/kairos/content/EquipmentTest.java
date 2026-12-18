package kairos.content;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EquipmentTest {

    @Test
    void weaponsGrowStrongerWithEachTier() {
        assertEquals(3, new Weapon(WeaponFamily.SWORD, Tier.POOR).attack());
        assertEquals(6, new Weapon(WeaponFamily.SWORD, Tier.AVERAGE).attack());
        assertEquals(10, new Weapon(WeaponFamily.SWORD, Tier.GOOD).attack());
        assertEquals(15, new Weapon(WeaponFamily.SWORD, Tier.GREAT).attack());
        assertEquals(7, new Weapon(WeaponFamily.DAGGER, Tier.GOOD).attack());
        assertEquals(10, new Weapon(WeaponFamily.DAGGER, Tier.POOR).critBonus());
    }

    @Test
    void staffsBoostSpellsAndAddOneToTheAttack() {
        Weapon staff = new Weapon(WeaponFamily.STAFF, Tier.AVERAGE);
        assertEquals(1, staff.attack());
        assertEquals(3, staff.spellBonus());
        assertEquals(10, new Weapon(WeaponFamily.STAFF, Tier.GREAT).spellBonus());
        assertEquals(0, new Weapon(WeaponFamily.SWORD, Tier.GREAT).spellBonus());
    }

    @Test
    void armorAddsDefense() {
        assertEquals(2, new Armor(Tier.POOR).defense());
        assertEquals(5, new Armor(Tier.AVERAGE).defense());
        assertEquals(9, new Armor(Tier.GOOD).defense());
        assertEquals(14, new Armor(Tier.GREAT).defense());
    }

    @Test
    void pricesFollowTheTierAndGreatGearIsNotSold() {
        assertEquals(30, new Weapon(WeaponFamily.STAFF, Tier.POOR).price());
        assertEquals(90, new Weapon(WeaponFamily.MACE, Tier.AVERAGE).price());
        assertEquals(220, new Weapon(WeaponFamily.SPEAR, Tier.GOOD).price());
        assertEquals(0, new Weapon(WeaponFamily.MACE, Tier.GREAT).price());
        assertEquals(20, new Armor(Tier.POOR).price());
        assertEquals(80, new Armor(Tier.AVERAGE).price());
        assertEquals(200, new Armor(Tier.GOOD).price());
        assertEquals(0, new Armor(Tier.GREAT).price());
    }

    @Test
    void weaponsAreNamedByFamily() {
        assertEquals("weapon.sword", new Weapon(WeaponFamily.SWORD, Tier.POOR).nameKey());
        assertEquals("weapon.staff", new Weapon(WeaponFamily.STAFF, Tier.GOOD).nameKey());
        assertEquals("armor", new Armor(Tier.POOR).nameKey());
    }
}
