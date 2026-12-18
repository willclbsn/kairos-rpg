package kairos.combat;

public record Skill(String nameKey, Resource resource, int cost, DamageType type, Reach reach, int power, SkillEffect effect) {

    public Skill(String nameKey, Resource resource, int cost, DamageType type, Reach reach, int power) {
        this(nameKey, resource, cost, type, reach, power, SkillEffect.NONE);
    }

    public boolean damaging() {
        return power > 0;
    }

    public boolean magic() {
        return switch (resource) {
            case MANA -> true;
            case TP -> false;
            case NONE -> damaging() && !type.physical() || effect instanceof SkillEffect.Inflict;
        };
    }
}
