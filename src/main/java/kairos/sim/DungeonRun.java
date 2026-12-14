package kairos.sim;

import kairos.content.Dungeon;
import kairos.content.Tier;

public record DungeonRun(Dungeon dungeon, int level, Tier tier, Kit kit) {
}
