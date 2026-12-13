package kairos.content;

public enum Tier {
    POOR,
    AVERAGE,
    GOOD,
    GREAT;

    public String nameKey() {
        return "tier." + name().toLowerCase();
    }
}
