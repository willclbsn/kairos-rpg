package kairos.combat;

public final class Combatant {

    private final Profile profile;
    private int hp;

    public Combatant(Profile profile) {
        this.profile = profile;
        this.hp = profile.maxHp();
    }

    public Profile profile() {
        return profile;
    }

    public int hp() {
        return hp;
    }

    public boolean alive() {
        return hp > 0;
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }
}
