package kairos.combat;

import kairos.game.Dice;

public final class Attack {

    private static final int BASE_HIT = 95;
    private static final int HIT_PER_AGILITY = 2;
    private static final int MIN_HIT = 50;
    private static final int MAX_HIT = 99;
    private static final int BASE_CRITICAL = 5;
    private static final int DEFENSE_OFFSET = 10;
    private static final double DAMAGE_SPREAD = 0.10;
    private static final double CRITICAL_MULTIPLIER = 1.5;
    private static final double WEAK_MULTIPLIER = 1.5;
    private static final double RESIST_MULTIPLIER = 0.5;

    private final Dice dice;

    public Attack(Dice dice) {
        this.dice = dice;
    }

    public Outcome strike(Combatant attacker, Combatant target, int packBonus) {
        Profile striker = attacker.profile();
        Profile defender = target.profile();
        if (!dice.chance(hitChance(striker, defender, packBonus))) {
            return Outcome.MISS;
        }
        Affinity affinity = defender.affinities().against(DamageType.PHYSICAL);
        if (affinity == Affinity.IMMUNE) {
            return Outcome.NULLIFIED;
        }
        boolean critical = dice.chance(BASE_CRITICAL + striker.attributes().luck() + striker.critBonus());
        int amount = damage(striker, defender, packBonus, critical, affinity);
        if (affinity == Affinity.REFLECT) {
            attacker.takeDamage(amount);
            return Outcome.REFLECTED;
        }
        target.takeDamage(amount);
        return critical || affinity == Affinity.WEAK ? Outcome.EXTRA : Outcome.NORMAL;
    }

    private int hitChance(Profile striker, Profile defender, int packBonus) {
        int agilityGap = striker.attributes().agility() - defender.attributes().agility();
        int chance = BASE_HIT + HIT_PER_AGILITY * agilityGap + packBonus;
        return Math.clamp(chance, MIN_HIT, MAX_HIT);
    }

    private int damage(Profile striker, Profile defender, int packBonus, boolean critical, Affinity affinity) {
        double attack = striker.physicalAttack() * (1 + packBonus / 100.0);
        double damage = striker.attackPower() * attack / (defender.defense() + DEFENSE_OFFSET);
        damage *= dice.spread(DAMAGE_SPREAD);
        if (critical) {
            damage *= CRITICAL_MULTIPLIER;
        }
        if (affinity == Affinity.WEAK) {
            damage *= WEAK_MULTIPLIER;
        } else if (affinity == Affinity.RESIST) {
            damage *= RESIST_MULTIPLIER;
        }
        return Math.max(1, (int) Math.round(damage));
    }
}
