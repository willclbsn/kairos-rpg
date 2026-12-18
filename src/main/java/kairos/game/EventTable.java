package kairos.game;

import java.util.List;

public record EventTable(List<Event> events) {

    public EventTable {
        events = List.copyOf(events);
    }

    public EventTable(Event... events) {
        this(List.of(events));
    }

    public int totalWeight() {
        return events.stream().mapToInt(Event::weight).sum();
    }

    public Event roll(Dice dice) {
        return dice.pickWeighted(events, Event::weight);
    }
}
