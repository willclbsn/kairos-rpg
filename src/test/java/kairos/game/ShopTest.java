package kairos.game;

import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.content.WeaponFamily;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopTest {

    @Test
    void everyConsumableIsSoldWithItsDailyStock() {
        Shop shop = new Shop(CharacterClass.WARRIOR);
        for (ItemType type : ItemType.values()) {
            assertEquals(type.dailyStock(), shop.left(new Ware.Consumable(type)), type.name());
        }
    }

    @Test
    void gearComesInTheWeaponOfTheClassAndUpToTheGoodTier() {
        List<Ware> gear = new Shop(CharacterClass.WARRIOR).wares().stream().filter(Ware.Gear.class::isInstance).toList();
        assertEquals(List.of(
                new Ware.Gear(new Weapon(WeaponFamily.SWORD, Tier.POOR)),
                new Ware.Gear(new Weapon(WeaponFamily.SWORD, Tier.AVERAGE)),
                new Ware.Gear(new Weapon(WeaponFamily.SWORD, Tier.GOOD)),
                new Ware.Gear(new Armor(Tier.POOR)),
                new Ware.Gear(new Armor(Tier.AVERAGE)),
                new Ware.Gear(new Armor(Tier.GOOD))), gear);
        assertTrue(new Shop(CharacterClass.MAGE).wares().contains(new Ware.Gear(new Weapon(WeaponFamily.STAFF, Tier.AVERAGE))));
        assertEquals(1, new Shop(CharacterClass.MAGE).left(new Ware.Gear(new Armor(Tier.GOOD))));
    }

    @Test
    void goodGearWaitsForLevelFive() {
        Shop shop = new Shop(CharacterClass.WARRIOR);
        Ware good = new Ware.Gear(new Weapon(WeaponFamily.SWORD, Tier.GOOD));
        assertTrue(shop.locked(good, 4));
        assertFalse(shop.locked(good, Shop.GOOD_TIER_LEVEL));
        assertFalse(shop.locked(new Ware.Gear(new Armor(Tier.AVERAGE)), 1));
        assertFalse(shop.locked(new Ware.Consumable(ItemType.LARGE_HEALTH_POTION), 1));
    }

    @Test
    void sellingOutLastsUntilTheNextRestock() {
        Shop shop = new Shop(CharacterClass.WARRIOR);
        Ware potion = new Ware.Consumable(ItemType.LARGE_HEALTH_POTION);
        shop.take(potion);
        assertEquals(0, shop.left(potion));
        assertThrows(IllegalStateException.class, () -> shop.take(potion));
        shop.restock();
        assertEquals(1, shop.left(potion));
    }

    @Test
    void theShopBuysBackForHalfThePriceButNotGreatGear() {
        assertEquals(7, new Ware.Consumable(ItemType.SMALL_HEALTH_POTION).salePrice());
        assertEquals(45, new Ware.Gear(new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE)).salePrice());
        assertTrue(new Ware.Gear(new Armor(Tier.GOOD)).sellable());
        assertFalse(new Ware.Gear(new Weapon(WeaponFamily.MACE, Tier.GREAT)).sellable());
    }

    @Test
    void theShopIsInTheVillage() {
        assertEquals(List.of(Service.SHOP), Location.VILLAGE.services());
        assertEquals(List.of(), Location.FOREST.services());
    }
}
