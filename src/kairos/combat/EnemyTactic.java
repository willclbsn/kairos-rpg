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
            return new Action.UseSkill(dice.pick(skills), target);
        }
        return new Action.Attack(target);
    }
}
