package kairos.game;

import kairos.content.Dungeon;
import kairos.content.Encounter;
import kairos.content.EnemyType;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public enum Location {
    VILLAGE,
    TRAINING_GROUND,
    TAVERN,
    FOREST(new Encounter(EnemyType.WOLF, 35), new Encounter(EnemyType.BOAR, 25),
            new Encounter(EnemyType.FUNGUS, 25), new Encounter(EnemyType.BANDIT, 15)),
    GUILD,
    DUNGEON(Dungeon.values());

    private final List<Encounter> encounters;
    private final List<Dungeon> dungeons;

    Location(Encounter... encounters) {
        this.encounters = List.of(encounters);
        this.dungeons = List.of();
    }

    Location(Dungeon[] dungeons) {
        this.encounters = List.of();
        this.dungeons = List.of(dungeons);
    }

    public static List<Location> huntingGrounds() {
        return Arrays.stream(values())
                .filter(location -> !location.encounters.isEmpty())
                .toList();
    }

    public String nameKey() {
        return "location." + name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public List<Activity> activities() {
        return Arrays.stream(Activity.values())
                .filter(activity -> activity.location() == this)
                .toList();
    }

    public List<Service> services() {
        return Arrays.stream(Service.values())
                .filter(service -> service.location() == this)
                .toList();
    }

    public List<Dungeon> dungeons() {
        return dungeons;
    }

    public List<Encounter> encounters() {
        return encounters;
    }

    public EnemyType rollEnemy(Dice dice) {
        return dice.pickWeighted(encounters, Encounter::weight).enemy();
    }
}
