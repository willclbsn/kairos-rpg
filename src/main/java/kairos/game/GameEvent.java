package kairos.game;

import kairos.combat.Item;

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

    record Recovered(int hp, int mana) implements GameEvent {
    }

    record NightSpent(Lodging lodging) implements GameEvent {
    }
}
