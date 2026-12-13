package kairos.content;

import kairos.combat.Affinities;
import kairos.combat.Affinity;
import kairos.combat.Attributes;
import kairos.combat.DamageType;
import kairos.combat.Profile;

import static kairos.combat.Affinity.RESIST;
import static kairos.combat.Affinity.WEAK;
import static kairos.combat.DamageType.FIRE;
import static kairos.combat.DamageType.ICE;
import static kairos.combat.DamageType.LIGHTNING;
import static kairos.combat.DamageType.PHYSICAL;
import static kairos.combat.DamageType.WIND;

public enum EnemyType {
    WOLF(18, new Attributes(5, 1, 3, 7, 3), 10, true, 1, affinities(WEAK, FIRE)),
    BOAR(32, new Attributes(7, 1, 6, 3, 2), 10, false, 1, affinities(WEAK, ICE)),
    FUNGUS(22, new Attributes(4, 5, 4, 2, 4), 8, false, 1, affinities(WEAK, FIRE)),
    BANDIT(30, new Attributes(7, 2, 4, 6, 6), 10, false, 1, affinities(WEAK, LIGHTNING)),
    GIANT_BAT(20, new Attributes(7, 2, 3, 10, 4), 10, true, 1, affinities(WEAK, WIND)),
    CAVE_SPIDER(34, new Attributes(8, 4, 5, 8, 6), 10, false, 1, affinities(WEAK, FIRE).with(RESIST, ICE)),
    LIVING_ROCK(60, new Attributes(11, 1, 14, 1, 1), 18, false, 1, Affinities.none()),
    SKELETON(30, new Attributes(8, 1, 7, 4, 2), 12, false, 1, affinities(WEAK, FIRE).with(RESIST, ICE)),
    GOBLIN(22, new Attributes(6, 2, 4, 6, 5), 10, true, 1, affinities(WEAK, ICE)),
    SPECTER(26, new Attributes(2, 8, 3, 7, 5), 6, false, 1, affinities(WEAK, FIRE, LIGHTNING).with(RESIST, PHYSICAL)),
    BOSS_1(140, new Attributes(12, 6, 10, 5, 5), 16, false, 2, affinities(WEAK, FIRE));

    private final int maxHp;
    private final Attributes attributes;
    private final int attackPower;
    private final boolean pack;
    private final int baseTurns;
    private final Affinities affinities;

    EnemyType(int maxHp, Attributes attributes, int attackPower, boolean pack, int baseTurns, Affinities affinities) {
        this.maxHp = maxHp;
        this.attributes = attributes;
        this.attackPower = attackPower;
        this.pack = pack;
        this.baseTurns = baseTurns;
        this.affinities = affinities;
    }

    private static Affinities affinities(Affinity affinity, DamageType... types) {
        return Affinities.none().with(affinity, types);
    }

    public String nameKey() {
        return "enemy." + name().toLowerCase().replace('_', '-');
    }

    public boolean pack() {
        return pack;
    }

    public int baseTurns() {
        return baseTurns;
    }

    public Profile profile() {
        return new Profile(nameKey(), attributes, maxHp, 0, 0, 0, attackPower, affinities);
    }
}
