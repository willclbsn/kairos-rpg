package kairos.game;

import kairos.content.Equipment;
import kairos.content.ItemType;

public sealed interface Ware {

    int price();

    default int salePrice() {
        return price() / 2;
    }

    default boolean sellable() {
        return price() > 0;
    }

    record Consumable(ItemType type) implements Ware {

        @Override
        public int price() {
            return type.price();
        }
    }

    record Gear(Equipment equipment) implements Ware {

        @Override
        public int price() {
            return equipment.price();
        }
    }
}
