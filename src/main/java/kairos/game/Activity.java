package kairos.game;

import kairos.game.Effect.Coins;
import kairos.game.Effect.Experience;
import kairos.game.Effect.Find;
import kairos.game.Effect.Recover;

import static kairos.content.ItemType.ANTIDOTE;
import static kairos.content.ItemType.SMALL_HEALTH_POTION;
import static kairos.game.Location.TAVERN;
import static kairos.game.Location.TRAINING_GROUND;
import static kairos.game.Location.VILLAGE;

public enum Activity {
    PRACTICE(TRAINING_GROUND, 1, new EventTable(
            new Event(90, "event.practice", new Experience(5, 10)),
            new Event(10, "event.practice-great", new Experience(20, 20)))),
    HELP_VILLAGERS(VILLAGE, 1, new EventTable(
            new Event(65, "event.help-paid", new Coins(8, 15), new Experience(3, 3)),
            new Event(20, "event.help-gift", new Find(SMALL_HEALTH_POTION, ANTIDOTE), new Experience(3, 3)),
            new Event(10, "event.help-rumor", new Experience(3, 3)),
            new Event(5, "event.help-grateful", new Coins(40, 40), new Experience(3, 3)))),
    REST(TAVERN, 1, new EventTable(
            new Event(100, "event.rest", new Recover(30))));

    private final Location location;
    private final int cost;
    private final EventTable events;

    Activity(Location location, int cost, EventTable events) {
        this.location = location;
        this.cost = cost;
        this.events = events;
    }

    public String nameKey() {
        return "activity." + name().toLowerCase().replace('_', '-');
    }

    public Location location() {
        return location;
    }

    public int cost() {
        return cost;
    }

    public EventTable events() {
        return events;
    }
}
