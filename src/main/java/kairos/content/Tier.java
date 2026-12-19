package kairos.content;

import java.util.Locale;

public enum Tier {
    POOR,
    AVERAGE,
    GOOD,
    GREAT;

    public String nameKey() {
        return "tier." + name().toLowerCase(Locale.ROOT);
    }
}
