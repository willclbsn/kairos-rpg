package kairos.combat;

public record Attributes(int strength, int magic, int vitality, int agility, int luck) {

    public Attributes plus(Attributes other) {
        return new Attributes(
                strength + other.strength,
                magic + other.magic,
                vitality + other.vitality,
                agility + other.agility,
                luck + other.luck);
    }

    public Attributes plus(Attribute attribute, int amount) {
        return switch (attribute) {
            case STRENGTH -> new Attributes(strength + amount, magic, vitality, agility, luck);
            case MAGIC -> new Attributes(strength, magic + amount, vitality, agility, luck);
            case VITALITY -> new Attributes(strength, magic, vitality + amount, agility, luck);
            case AGILITY -> new Attributes(strength, magic, vitality, agility + amount, luck);
            case LUCK -> new Attributes(strength, magic, vitality, agility, luck + amount);
        };
    }

    public Attributes times(int factor) {
        return new Attributes(strength * factor, magic * factor, vitality * factor, agility * factor, luck * factor);
    }

    public int get(Attribute attribute) {
        return switch (attribute) {
            case STRENGTH -> strength;
            case MAGIC -> magic;
            case VITALITY -> vitality;
            case AGILITY -> agility;
            case LUCK -> luck;
        };
    }
}
