package kairos.game;

import kairos.content.ItemType;

import java.util.List;

public sealed interface Effect {

    record Experience(int min, int max) implements Effect {
    }

    record Coins(int min, int max) implements Effect {
    }

    record Find(List<ItemType> items) implements Effect {

        public Find {
            items = List.copyOf(items);
        }

        public Find(ItemType... items) {
            this(List.of(items));
        }
    }

    record Recover(int percent) implements Effect {
    }
}
