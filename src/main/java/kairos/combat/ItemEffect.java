package kairos.combat;

import java.util.Set;

public sealed interface ItemEffect {

    record Heal(int amount) implements ItemEffect {
    }

    record RestoreMana(int amount) implements ItemEffect {
    }

    record Blast(DamageType type, int damage) implements ItemEffect {
    }

    record Cure(Set<Condition> conditions) implements ItemEffect {

        public Cure {
            conditions = Set.copyOf(conditions);
        }

        public boolean cures(Condition condition) {
            return conditions.contains(condition);
        }
    }

    record Boost(Stat stat) implements ItemEffect {
    }
}
