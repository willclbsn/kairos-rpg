package kairos.combat;

import java.util.Locale;

public enum Attribute {
    STRENGTH,
    MAGIC,
    VITALITY,
    AGILITY,
    LUCK;

    public String nameKey() {
        return "attribute." + name().toLowerCase(Locale.ROOT);
    }
}
