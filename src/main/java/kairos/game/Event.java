package kairos.game;

import java.util.List;

public record Event(int weight, String nameKey, List<Effect> effects) {

    public Event {
        effects = List.copyOf(effects);
    }

    public Event(int weight, String nameKey, Effect... effects) {
        this(weight, nameKey, List.of(effects));
    }
}
