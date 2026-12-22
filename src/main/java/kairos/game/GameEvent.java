package kairos.game;

import kairos.combat.Ending;
import kairos.combat.Item;
import kairos.content.Equipment;
import kairos.content.Material;

public sealed interface GameEvent {

    record DayStarted(int day) implements GameEvent {
    }

    record EventDrawn(Event event) implements GameEvent {
    }

    record ExperienceGained(int amount) implements GameEvent {
    }

    record LevelReached(int level) implements GameEvent {
    }

    record GoldGained(int amount) implements GameEvent {
    }

    record ItemFound(Item item) implements GameEvent {
    }

    record NoRoomForItem(Item item, int gold) implements GameEvent {
    }

    record MaterialsSold(Material material, int count, int gold) implements GameEvent {
    }

    record EquipmentFound(Equipment equipment) implements GameEvent {
    }

    record NoteTaken(String note) implements GameEvent {
    }

    record NothingNew() implements GameEvent {
    }

    record HealthLost(int amount) implements GameEvent {
    }

    record Recovered(int hp, int mana) implements GameEvent {
    }

    record BattleEnded(Ending ending) implements GameEvent {
    }

    record BountyPaid() implements GameEvent {
    }

    record GoldStolen(int amount) implements GameEvent {
    }

    record Died(int day, int level) implements GameEvent {
    }

    record NightSpent(Lodging lodging) implements GameEvent {
    }

    record Bought(Ware ware, int quantity, int gold) implements GameEvent {
    }

    record Sold(Ware ware, int quantity, int gold) implements GameEvent {
    }

    record ItemUsed(Item item) implements GameEvent {
    }

    record Equipped(Equipment equipment) implements GameEvent {
    }
}
