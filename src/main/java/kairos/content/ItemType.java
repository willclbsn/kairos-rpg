package kairos.content;

import kairos.combat.Condition;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.ItemEffect.Blast;
import kairos.combat.ItemEffect.Boost;
import kairos.combat.ItemEffect.Cure;
import kairos.combat.ItemEffect.Heal;
import kairos.combat.ItemEffect.RestoreMana;

import java.util.EnumSet;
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
    SMALL_HEALTH_POTION(new Heal(30)),
    MEDIUM_HEALTH_POTION(new Heal(80)),
    LARGE_HEALTH_POTION(new Heal(200)),
    SMALL_MANA_POTION(new RestoreMana(15)),
    MEDIUM_MANA_POTION(new RestoreMana(40)),
    LARGE_MANA_POTION(new RestoreMana(100)),
    ANTIDOTE(new Cure(Set.of(POISON))),
    REMEDY(new Cure(EnumSet.allOf(Condition.class))),
    ATTACK_BOOST(new Boost(ATTACK)),
    DEFENSE_BOOST(new Boost(DEFENSE)),
    AGILITY_BOOST(new Boost(AGILITY)),
    SMALL_FIRE_STONE(new Blast(FIRE, 30)),
    SMALL_ICE_STONE(new Blast(ICE, 30)),
    SMALL_LIGHTNING_STONE(new Blast(LIGHTNING, 30)),
    SMALL_WIND_STONE(new Blast(WIND, 30)),
    LARGE_FIRE_STONE(new Blast(FIRE, 80)),
    LARGE_ICE_STONE(new Blast(ICE, 80)),
    LARGE_LIGHTNING_STONE(new Blast(LIGHTNING, 80)),
    LARGE_WIND_STONE(new Blast(WIND, 80));

    private final Item item;

    ItemType(ItemEffect effect) {
        this.item = new Item("item." + name().toLowerCase().replace('_', '-'), effect);
    }

    public Item item() {
        return item;
    }
}
