package kairos.content;

import kairos.combat.Bag;
import kairos.combat.Condition;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.Stat;
import kairos.i18n.Language;
import kairos.i18n.Messages;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemTypeTest {

    @Test
    void antidoteCuresOnlyPoisonAndRemedyCuresEverything() {
        ItemEffect.Cure antidote = assertInstanceOf(ItemEffect.Cure.class, ItemType.ANTIDOTE.item().effect());
        ItemEffect.Cure remedy = assertInstanceOf(ItemEffect.Cure.class, ItemType.REMEDY.item().effect());
        assertTrue(antidote.cures(Condition.POISON));
        assertFalse(antidote.cures(Condition.SLEEP));
        for (Condition condition : Condition.values()) {
            assertTrue(remedy.cures(condition));
        }
    }

    @Test
    void eachBoostRaisesItsOwnAttribute() {
        assertEquals(Stat.ATTACK, assertInstanceOf(ItemEffect.Boost.class, ItemType.ATTACK_BOOST.item().effect()).stat());
        assertEquals(Stat.DEFENSE, assertInstanceOf(ItemEffect.Boost.class, ItemType.DEFENSE_BOOST.item().effect()).stat());
        assertEquals(Stat.AGILITY, assertInstanceOf(ItemEffect.Boost.class, ItemType.AGILITY_BOOST.item().effect()).stat());
    }

    @Test
    void everyItemHasAName() {
        Messages messages = Messages.load(Language.PORTUGUESE);
        for (ItemType type : ItemType.values()) {
            assertDoesNotThrow(() -> messages.get(type.item().nameKey()), type.name());
        }
    }

    @Test
    void onlyTwoOfEachStoneFitInTheBag() {
        Bag bag = Bag.empty().add(ItemType.SMALL_LIGHTNING_STONE.item(), 1);
        assertTrue(ItemType.SMALL_LIGHTNING_STONE.fitsIn(bag));
        assertEquals(1, ItemType.SMALL_LIGHTNING_STONE.room(bag));
        bag.add(ItemType.SMALL_LIGHTNING_STONE.item(), 1);
        assertFalse(ItemType.SMALL_LIGHTNING_STONE.fitsIn(bag));
        assertEquals(0, ItemType.SMALL_LIGHTNING_STONE.room(bag));
        assertTrue(ItemType.SMALL_FIRE_STONE.fitsIn(bag));
        bag.add(ItemType.SMALL_HEALTH_POTION.item(), 20);
        assertTrue(ItemType.SMALL_HEALTH_POTION.fitsIn(bag));
    }

    @Test
    void pricesAndDailyStockFollowTheShopTable() {
        assertEquals(15, ItemType.SMALL_HEALTH_POTION.price());
        assertEquals(5, ItemType.SMALL_HEALTH_POTION.dailyStock());
        assertEquals(160, ItemType.LARGE_MANA_POTION.price());
        assertEquals(1, ItemType.LARGE_MANA_POTION.dailyStock());
        assertEquals(25, ItemType.REMEDY.price());
        assertEquals(25, ItemType.SMALL_WIND_STONE.price());
        assertEquals(2, ItemType.SMALL_WIND_STONE.dailyStock());
        for (ItemType type : ItemType.values()) {
            assertTrue(type.price() > 0, type.name());
            assertTrue(type.dailyStock() > 0, type.name());
        }
    }

    @Test
    void eachItemLeadsBackToItsType() {
        for (ItemType type : ItemType.values()) {
            assertEquals(Optional.of(type), ItemType.of(type.item()), type.name());
        }
        assertEquals(Optional.empty(), ItemType.of(new Item("item.unknown", new ItemEffect.Heal(1))));
    }
}
