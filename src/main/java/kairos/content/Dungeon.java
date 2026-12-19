package kairos.content;

import kairos.game.Dice;

import java.util.List;
import java.util.Locale;

public enum Dungeon {
    DUNGEON_1(4, 3, EnemyType.BOSS_1,
            List.of(
                    new Encounter(EnemyType.SKELETON, 40),
                    new Encounter(EnemyType.GOBLIN, 35),
                    new Encounter(EnemyType.SPECTER, 25)),
            List.of("note.boss-1.thunder", "note.boss-1.twice", "note.boss-1.flash", "note.boss-1.stones"));

    private final int recommendedLevel;
    private final int encounters;
    private final EnemyType boss;
    private final List<Encounter> table;
    private final List<String> notes;

    Dungeon(int recommendedLevel, int encounters, EnemyType boss, List<Encounter> table, List<String> notes) {
        this.recommendedLevel = recommendedLevel;
        this.encounters = encounters;
        this.boss = boss;
        this.table = table;
        this.notes = notes;
    }

    public String nameKey() {
        return "dungeon." + name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public int recommendedLevel() {
        return recommendedLevel;
    }

    public int encounters() {
        return encounters;
    }

    public EnemyType boss() {
        return boss;
    }

    public List<String> notes() {
        return notes;
    }

    public EnemyType rollEncounter(Dice dice) {
        return dice.pickWeighted(table, Encounter::weight).enemy();
    }
}
