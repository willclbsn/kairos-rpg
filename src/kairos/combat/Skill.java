package kairos.combat;

public record Skill(String nameKey, Resource resource, int cost, DamageType type, Reach reach, int power) {
}
