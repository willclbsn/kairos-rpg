package kairos.combat;

public final class Combatant {

    private static final int MAX_TP = 100;

    private final Profile profile;
    private int hp;
    private int mana;
    private int tp;

    public Combatant(Profile profile) {
        this.profile = profile;
        this.hp = profile.maxHp();
        this.mana = profile.maxMana();
    }

    public Profile profile() {
        return profile;
    }

    public int hp() {
        return hp;
    }

    public int mana() {
        return mana;
    }

    public int tp() {
        return tp;
    }

    public boolean alive() {
        return hp > 0;
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        hp = Math.min(profile.maxHp(), hp + amount);
    }

    public void restoreMana(int amount) {
        mana = Math.min(profile.maxMana(), mana + amount);
    }

    public void gainTp(int amount) {
        if (profile.resource() == Resource.TP) {
            tp = Math.min(MAX_TP, tp + amount);
        }
    }

    public void resetTp() {
        tp = 0;
    }

    public boolean canAfford(Skill skill) {
        return switch (skill.resource()) {
            case NONE -> true;
            case MANA -> mana >= skill.cost();
            case TP -> tp >= skill.cost();
        };
    }

    public void pay(Skill skill) {
        if (!canAfford(skill)) {
            throw new IllegalStateException("Not enough " + skill.resource() + " for " + skill.nameKey());
        }
        switch (skill.resource()) {
            case MANA -> mana -= skill.cost();
            case TP -> tp -= skill.cost();
            case NONE -> {
            }
        }
    }
}
