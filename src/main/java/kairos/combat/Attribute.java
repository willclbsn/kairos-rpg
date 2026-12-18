package kairos.combat;

public enum Attribute {
    STRENGTH,
    MAGIC,
    VITALITY,
    AGILITY,
    LUCK;

    public String nameKey() {
        return "attribute." + name().toLowerCase();
    }
}
