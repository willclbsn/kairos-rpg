package kairos.sim;

import kairos.combat.Combatant;
import kairos.combat.Profile;
import kairos.combat.Side;
import kairos.content.EnemyType;
import kairos.content.Tier;

import java.util.ArrayList;
import java.util.List;

public record Scenario(EnemyType enemy, int count, int level, Tier tier) {

    public Side enemies() {
        Profile profile = enemy.profile();
        List<Combatant> members = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            members.add(new Combatant(profile));
        }
        return new Side(members, enemy.baseTurns(), enemy.pack());
    }
}
