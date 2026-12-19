package kairos.game;

public enum Lodging {
    TAVERN(10, 100),
    CAMP(0, 10);

    private final int cost;
    private final int percent;

    Lodging(int cost, int percent) {
        this.cost = cost;
        this.percent = percent;
    }

    public String nameKey() {
        return "lodging." + name().toLowerCase();
    }

    public int cost() {
        return cost;
    }

    public int percent() {
        return percent;
    }
}
