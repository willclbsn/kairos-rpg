package kairos.sim;

import kairos.combat.Action;
import kairos.combat.Combatant;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.combat.SkillEffect;
import kairos.combat.Tactic;

import java.util.Comparator;

final class ButtonMasher implements Tactic {

    @Override
    public Action choose(Combatant actor, Side own, Side foes) {
        Combatant target = foes.living().getFirst();
        return actor.profile().skills().stream()
                .filter(skill -> skill.damaging() && skill.effect() instanceof SkillEffect.None && actor.canAfford(skill))
                .max(Comparator.comparingInt(Skill::power))
                .<Action>map(skill -> new Action.UseSkill(skill, target))
                .orElse(new Action.Attack(target));
    }
}
