package kairos.content;

import kairos.combat.Bag;
import kairos.combat.Condition;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.ItemEffect.Blast;
import kairos.combat.ItemEffect.Boost;
import kairos.combat.ItemEffect.Cure;
import kairos.combat.ItemEffect.Heal;
import kairos.combat.ItemEffect.RestoreMana;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static kairos.combat.Condition.POISON;
import static kairos.combat.DamageType.FIRE;
import static kairos.combat.DamageType.ICE;
import static kairos.combat.DamageType.LIGHTNING;
import static kairos.combat.DamageType.WIND;
import static kairos.combat.Stat.AGILITY;
import static kairos.combat.Stat.ATTACK;
import static kairos.combat.Stat.DEFENSE;

public enum ItemType {
    SMALL_HEALTH_POTION(new Heal(30), 15, 5),
    MEDIUM_HEALTH_POTION(new Heal(80), 45, 3),
    LARGE_HEALTH_POTION(new Heal(200), 120, 1),
    SMALL_MANA_POTION(new RestoreMana(15), 20, 5),
    MEDIUM_MANA_POTION(new RestoreMana(40), 60, 3),
    LARGE_MANA_POTION(new RestoreMana(100), 160, 1),
    ANTIDOTE(new Cure(Set.of(POISON)), 10, 3),
    REMEDY(new Cure(EnumSet.allOf(Condition.class)), 25, 2),
    ATTACK_BOOST(new Boost(ATTACK), 40, 1),
    DEFENSE_BOOST(new Boost(DEFENSE), 40, 1),
    AGILITY_BOOST(new Boost(AGILITY), 40, 1),
    SMALL_FIRE_STONE(new Blast(FIRE, 30), 25, 2),
    SMALL_ICE_STONE(new Blast(ICE, 30), 25, 2),
    SMALL_LIGHTNING_STONE(new Blast(LIGHTNING, 30), 25, 2),
    SMALL_WIND_STONE(new Blast(WIND, 30), 25, 2);

    public static final int STONE_LIMIT = 2;

    private final Item item;
    private final int price;
    private final int dailyStock;

    ItemType(ItemEffect effect, int price, int dailyStock) {
        this.item = new Item("item." + name().toLowerCase(Locale.ROOT).replace('_', '-'), effect);
        this.price = price;
        this.dailyStock = dailyStock;
    }

    public static Optional<ItemType> of(Item item) {
        return Arrays.stream(values()).filter(type -> type.item.equals(item)).findFirst();
    }

    public Item item() {
        return item;
    }

    public int price() {
        return price;
    }

    public int dailyStock() {
        return dailyStock;
    }

    public int room(Bag bag) {
        return item.effect() instanceof Blast ? Math.max(STONE_LIMIT - bag.count(item), 0) : Integer.MAX_VALUE;
    }

    public boolean fitsIn(Bag bag) {
        return room(bag) > 0;
    }
}
