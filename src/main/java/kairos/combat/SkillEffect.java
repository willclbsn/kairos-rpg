package kairos.combat;

public sealed interface SkillEffect {

    SkillEffect NONE = new None();

    record None() implements SkillEffect {
    }

    record Shift(Stat stat, int levels) implements SkillEffect {
    }

    record Inflict(Condition condition, int chance) implements SkillEffect {
    }

    record Ready(Stance stance) implements SkillEffect {
    }
}
