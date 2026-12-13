package kairos.sim;

import kairos.content.EnemyType;
import kairos.content.Tier;

public record Scenario(EnemyType enemy, int count, int level, Tier tier, Kit kit) {
}
