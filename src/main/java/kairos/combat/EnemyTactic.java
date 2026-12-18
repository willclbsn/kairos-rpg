package kairos.combat;

import kairos.game.Dice;

import java.util.List;

public final class EnemyTactic implements Tactic {

    private static final int SKILL_CHANCE = 30;
    private static final int BOSS_SKILL_CHANCE = 50;

    private final Dice dice;

    public EnemyTactic(Dice dice) {
        this.dice = dice;
    }

    @Override
    public Action choose(Combatant actor, Side own, Side foes) {
        Combatant target = dice.pick(foes.living());
        List<Skill> skills = actor.profile().skills();
        int chance = own.boss() ? BOSS_SKILL_CHANCE : SKILL_CHANCE;
        if (!skills.isEmpty() && dice.chance(chance)) {
            Skill skill = dice.pick(skills);
            if (worthUsing(skill, actor, target)) {
                return new Action.UseSkill(skill, skill.reach() == Reach.SELF ? actor : target);
            }
        }
        return new Action.Attack(target);
    }

    private static boolean worthUsing(Skill skill, Combatant actor, Combatant target) {
        if (actor.has(Condition.SILENCE) && skill.magic()) {
            return false;
        }
        if (skill.damaging()) {
            return true;
        }
        return switch (skill.effect()) {
            case SkillEffect.None none -> false;
            case SkillEffect.Shift shift -> !alreadyShifted(skill.reach() == Reach.SELF ? actor : target, shift);
            case SkillEffect.Inflict inflict -> !target.immuneTo(inflict.condition()) && !target.has(inflict.condition());
            case SkillEffect.Ready ready -> !actor.holds(ready.stance());
        };
    }

    private static boolean alreadyShifted(Combatant subject, SkillEffect.Shift shift) {
        return Integer.signum(subject.level(shift.stat())) == Integer.signum(shift.levels());
    }
}
