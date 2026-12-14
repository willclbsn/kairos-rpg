package kairos.combat;

import kairos.content.ItemType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BagTest {

    private final Item potion = ItemType.SMALL_HEALTH_POTION.item();
    private final Item stone = ItemType.SMALL_FIRE_STONE.item();

    @Test
    void countsEachItemAndTheTotal() {
        Bag bag = Bag.empty().add(potion, 2).add(stone, 1).add(potion, 1);
        assertEquals(3, bag.count(potion));
        assertEquals(1, bag.count(stone));
        assertEquals(4, bag.total());
    }

    @Test
    void takingAnItemRemovesOne() {
        Bag bag = Bag.empty().add(potion, 2);
        bag.take(potion);
        assertEquals(1, bag.count(potion));
    }

    @Test
    void usedUpItemsLeaveTheList() {
        Bag bag = Bag.empty().add(potion, 1).add(stone, 1);
        bag.take(potion);
        assertEquals(List.of(stone), bag.items());
    }

    @Test
    void takingAMissingItemIsRejected() {
        Bag bag = Bag.empty();
        assertThrows(IllegalStateException.class, () -> bag.take(potion));
    }
}
