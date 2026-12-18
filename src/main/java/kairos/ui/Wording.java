package kairos.ui;

import kairos.combat.Condition;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.Stat;
import kairos.content.Armor;
import kairos.content.Equipment;
import kairos.content.Weapon;
import kairos.game.Ware;
import kairos.i18n.Messages;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class Wording {

    private final Messages messages;

    Wording(Messages messages) {
        this.messages = messages;
    }

    static String key(Enum<?> constant) {
        return constant.name().toLowerCase(Locale.ROOT);
    }

    String item(Item item) {
        return switch (item.effect()) {
            case ItemEffect.Heal heal -> messages.get("effect.heal", heal.amount());
            case ItemEffect.RestoreMana restore -> messages.get("effect.mana", restore.amount());
            case ItemEffect.Blast blast -> messages.get("effect.blast", blast.damage(), messages.get("type." + key(blast.type())));
            case ItemEffect.Cure cure -> cure.conditions().size() == Condition.values().length
                    ? messages.get("effect.cure-all")
                    : messages.get("effect.cure", joined(cure.conditions().stream().sorted()
                    .map(condition -> messages.get("condition." + key(condition))).toList()));
            case ItemEffect.Boost boost -> messages.get("effect.level", stat(boost.stat()), level(1));
        };
    }

    String equipment(Equipment equipment) {
        return messages.get(equipment.nameKey(), equipment.tier().ordinal());
    }

    String bonus(Equipment equipment) {
        return switch (equipment) {
            case Weapon weapon -> weaponBonus(weapon);
            case Armor armor -> messages.get("bonus.defense", armor.defense());
        };
    }

    String ware(Ware ware) {
        return switch (ware) {
            case Ware.Consumable consumable -> messages.get(consumable.type().item().nameKey());
            case Ware.Gear gear -> equipment(gear.equipment());
        };
    }

    String effect(Ware ware) {
        return switch (ware) {
            case Ware.Consumable consumable -> item(consumable.type().item());
            case Ware.Gear gear -> bonus(gear.equipment());
        };
    }

    String stat(Stat stat) {
        return messages.get("stat." + key(stat));
    }

    String level(int level) {
        return level == 0 ? messages.get("level.normal") : String.format(Locale.ROOT, "%+d", level);
    }

    String joined(List<String> parts) {
        if (parts.size() == 1) {
            return parts.getFirst();
        }
        String head = String.join(", ", parts.subList(0, parts.size() - 1));
        return head + " " + messages.get("word.and") + " " + parts.getLast();
    }

    private String weaponBonus(Weapon weapon) {
        List<String> parts = new ArrayList<>();
        if (weapon.spellBonus() > 0) {
            parts.add(messages.get("bonus.spell", weapon.spellBonus()));
        }
        parts.add(messages.get("bonus.attack", weapon.attack()));
        if (weapon.critBonus() > 0) {
            parts.add(messages.get("bonus.critical", weapon.critBonus()));
        }
        return String.join(", ", parts);
    }
}
