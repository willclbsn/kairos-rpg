package kairos.sim;

import kairos.combat.Bag;
import kairos.content.ItemType;

import java.util.List;
import java.util.Locale;

import static kairos.content.ItemType.AGILITY_BOOST;
import static kairos.content.ItemType.ANTIDOTE;
import static kairos.content.ItemType.ATTACK_BOOST;
import static kairos.content.ItemType.DEFENSE_BOOST;
import static kairos.content.ItemType.MEDIUM_HEALTH_POTION;
import static kairos.content.ItemType.REMEDY;
import static kairos.content.ItemType.SMALL_FIRE_STONE;
import static kairos.content.ItemType.SMALL_HEALTH_POTION;
import static kairos.content.ItemType.SMALL_ICE_STONE;
import static kairos.content.ItemType.SMALL_LIGHTNING_STONE;
import static kairos.content.ItemType.SMALL_MANA_POTION;
import static kairos.content.ItemType.SMALL_WIND_STONE;

public enum Kit {
    NONE,
    STARTER(SMALL_HEALTH_POTION, SMALL_HEALTH_POTION),
    DUNGEON(MEDIUM_HEALTH_POTION, SMALL_HEALTH_POTION, SMALL_HEALTH_POTION, SMALL_MANA_POTION, SMALL_MANA_POTION),
    STONES(SMALL_FIRE_STONE, SMALL_ICE_STONE, SMALL_LIGHTNING_STONE, SMALL_WIND_STONE),
    SUPPORT(ANTIDOTE, REMEDY, ATTACK_BOOST, DEFENSE_BOOST, AGILITY_BOOST);

    private final List<ItemType> items;

    Kit(ItemType... items) {
        this.items = List.of(items);
    }

    public String nameKey() {
        return "sim.kit." + name().toLowerCase(Locale.ROOT);
    }

    public Bag bag() {
        Bag bag = Bag.empty();
        items.forEach(type -> bag.add(type.item(), 1));
        return bag;
    }
}
