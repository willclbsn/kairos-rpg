package kairos.combat;

public sealed interface Action {

    record Attack(Combatant target) implements Action {
    }

    record UseSkill(Skill skill, Combatant target) implements Action {
    }

    record UseItem(Item item, Combatant target) implements Action {
    }

    record Flee() implements Action {
    }
}
