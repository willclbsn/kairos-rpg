package kairos.combat;

public sealed interface BattleEvent {

    record Started(Side heroes, Side enemies) implements BattleEvent {
    }

    record RoundStarted(int round) implements BattleEvent {
    }

    record PhaseStarted(Side side) implements BattleEvent {
    }

    record TurnsLeft(Side side, int full, int blinking) implements BattleEvent {
    }

    record Acted(Combatant actor, Action action) implements BattleEvent {
    }

    record ActionLost(Combatant actor, Condition condition) implements BattleEvent {
    }

    record Damaged(Combatant target, int amount, boolean critical, Affinity affinity) implements BattleEvent {
    }

    record Missed(Combatant target) implements BattleEvent {
    }

    record Nullified(Combatant target) implements BattleEvent {
    }

    record Reflected(Combatant target, Combatant attacker, int amount) implements BattleEvent {
    }

    record Countered(Combatant defender, Combatant attacker) implements BattleEvent {
    }

    record Healed(Combatant target, int amount) implements BattleEvent {
    }

    record ManaRestored(Combatant target, int amount) implements BattleEvent {
    }

    record LevelChanged(Combatant target, Stat stat, int level) implements BattleEvent {
    }

    record LevelExpired(Combatant target, Stat stat) implements BattleEvent {
    }

    record Afflicted(Combatant target, Condition condition) implements BattleEvent {
    }

    record Resisted(Combatant target, Condition condition) implements BattleEvent {
    }

    record Immune(Combatant target, Condition condition) implements BattleEvent {
    }

    record Recovered(Combatant target, Condition condition) implements BattleEvent {
    }

    record PoisonDamage(Combatant target, int amount) implements BattleEvent {
    }

    record Readied(Combatant actor, Stance stance) implements BattleEvent {
    }

    record EscapeFailed(Combatant actor) implements BattleEvent {
    }

    record Escaped(Combatant actor) implements BattleEvent {
    }

    record Fell(Combatant combatant) implements BattleEvent {
    }
}
