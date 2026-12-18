package kairos.game;

public enum Service {
    SHOP(Location.VILLAGE);

    private final Location location;

    Service(Location location) {
        this.location = location;
    }

    public String nameKey() {
        return "service." + name().toLowerCase();
    }

    public Location location() {
        return location;
    }
}
