package kairos.content;

import kairos.game.Dice;

import java.util.List;

public enum Dungeon {
    DUNGEON_1(3, EnemyType.BOSS_1, List.of(
            new Encounter(EnemyType.SKELETON, 40),
            new Encounter(EnemyType.GOBLIN, 35),
            new Encounter(EnemyType.SPECTER, 25)));

    private final int encounters;
    private final EnemyType boss;
    private final List<Encounter> table;

    Dungeon(int encounters, EnemyType boss, List<Encounter> table) {
        this.encounters = encounters;
        this.boss = boss;
        this.table = table;
    }

    public String nameKey() {
        return "dungeon." + name().toLowerCase().replace('_', '-');
    }

    public int encounters() {
        return encounters;
    }

    public EnemyType boss() {
        return boss;
    }

    public EnemyType rollEncounter(Dice dice) {
        int roll = dice.below(table.stream().mapToInt(Encounter::weight).sum());
        for (Encounter encounter : table) {
            roll -= encounter.weight();
            if (roll < 0) {
                return encounter.enemy();
            }
        }
        throw new IllegalStateException("The encounter table is empty");
    }
}
