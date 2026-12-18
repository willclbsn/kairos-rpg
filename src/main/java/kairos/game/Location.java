package kairos.game;

import java.util.Arrays;
import java.util.List;

public enum Location {
    VILLAGE,
    TRAINING_GROUND,
    TAVERN,
    FOREST,
    GUILD,
    DUNGEON;

    public String nameKey() {
        return "location." + name().toLowerCase().replace('_', '-');
    }

    public List<Activity> activities() {
        return Arrays.stream(Activity.values())
                .filter(activity -> activity.location() == this)
                .toList();
    }
}
