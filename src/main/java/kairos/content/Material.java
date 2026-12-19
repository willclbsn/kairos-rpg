package kairos.content;

import java.util.Locale;

public enum Material implements Loot {
    LEATHER(6),
    ORE(10),
    SILK(8),
    HERB(4);

    private final int price;

    Material(int price) {
        this.price = price;
    }

    public String nameKey() {
        return "material." + name().toLowerCase(Locale.ROOT);
    }

    public int price() {
        return price;
    }
}
