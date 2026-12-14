package kairos.combat;

public sealed interface ItemEffect {

    record Heal(int amount) implements ItemEffect {
    }

    record RestoreMana(int amount) implements ItemEffect {
    }

    record Blast(DamageType type, int damage) implements ItemEffect {
    }
}
