package kairos.game;

import java.util.Locale;

public enum Service {
    SHOP(Location.VILLAGE);

    private final Location location;

    Service(Location location) {
        this.location = location;
    }

    public String nameKey() {
        return "service." + name().toLowerCase(Locale.ROOT);
    }

    public Location location() {
        return location;
    }
}
