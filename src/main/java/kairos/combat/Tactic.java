package kairos.combat;

public interface Tactic {

    Action choose(Combatant actor, Side own, Side foes);
}
