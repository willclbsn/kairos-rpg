package kairos.game;

import kairos.game.Effect.Clue;
import kairos.game.Effect.Coins;
import kairos.game.Effect.Collect;
import kairos.game.Effect.Experience;
import kairos.game.Effect.Fight;
import kairos.game.Effect.Find;
import kairos.game.Effect.Hunt;
import kairos.game.Effect.Recover;
import kairos.game.Effect.Setback;

import java.util.Locale;

import static kairos.content.ItemType.ANTIDOTE;
import static kairos.content.ItemType.SMALL_HEALTH_POTION;
import static kairos.content.Material.HERB;
import static kairos.game.Location.FOREST;
import static kairos.game.Location.GUILD;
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
            new Event(10, "event.help-rumor", new Clue(), new Experience(3, 3)),
            new Event(5, "event.help-grateful", new Coins(40, 40), new Experience(3, 3)))),
    REST(TAVERN, 1, new EventTable(
            new Event(100, "event.rest", new Recover(30)))),
    EXPLORE_FOREST(FOREST, 2, 2, new EventTable(
            new Event(55, "event.forest-fight", new Fight()),
            new Event(25, "event.forest-coins", new Coins(10, 25)),
            new Event(15, "event.forest-herbs", new Collect(HERB, 1, 2)),
            new Event(5, "event.forest-thorns", new Setback(10)))),
    GUILD_MISSION(GUILD, 2, new EventTable(
            new Event(50, "event.guild-hunt", new Hunt(25, 40, 15)),
            new Event(30, "event.guild-delivery", new Coins(20, 30), new Experience(10, 10)),
            new Event(10, "event.guild-investigation", new Clue(), new Coins(20, 20)),
            new Event(10, "event.guild-ambush", new Setback(15))));

    private final Location location;
    private final int cost;
    private final int draws;
    private final EventTable events;

    Activity(Location location, int cost, EventTable events) {
        this(location, cost, 1, events);
    }

    Activity(Location location, int cost, int draws, EventTable events) {
        this.location = location;
        this.cost = cost;
        this.draws = draws;
        this.events = events;
    }

    public String nameKey() {
        return "activity." + name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public Location location() {
        return location;
    }

    public int cost() {
        return cost;
    }

    public int draws() {
        return draws;
    }

    public EventTable events() {
        return events;
    }
}
