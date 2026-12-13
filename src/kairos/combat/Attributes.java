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

    public Attributes times(int factor) {
        return new Attributes(strength * factor, magic * factor, vitality * factor, agility * factor, luck * factor);
    }
}
