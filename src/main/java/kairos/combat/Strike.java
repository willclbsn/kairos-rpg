package kairos.combat;

import kairos.game.Dice;

public final class Strike {

    private static final int BASE_HIT = 95;
    private static final int HIT_PER_AGILITY = 2;
    private static final int MIN_HIT = 50;
    private static final int MAX_HIT = 99;
    private static final int BASE_CRITICAL = 5;
    private static final int DEFENSE_OFFSET = 10;
    private static final double DAMAGE_SPREAD = 0.10;
    private static final double CRITICAL_MULTIPLIER = 1.5;
    private static final int TP_PER_HIT_TAKEN = 10;

    private final Dice dice;

    public Strike(Dice dice) {
        this.dice = dice;
    }

    public static double baseDamage(int power, double attack, int defense) {
        return power * attack / (defense + DEFENSE_OFFSET);
    }

    public Outcome hit(Combatant attacker, Combatant target, DamageType type, int power, int packBonus, BattleLog log) {
        Profile striker = attacker.profile();
        Profile defender = target.profile();
        if (!dice.chance(hitChance(striker, defender, packBonus))) {
            log.record(new BattleEvent.Missed(target));
            return Outcome.MISS;
        }
        Affinity affinity = defender.affinities().against(type);
        if (affinity == Affinity.IMMUNE) {
            log.record(new BattleEvent.Nullified(target));
            return Outcome.NULLIFIED;
        }
        boolean critical = type.physical() && dice.chance(criticalChance(striker));
        double attack = striker.attackWith(type) * (1 + packBonus / 100.0);
        double damage = baseDamage(power, attack, defender.defense()) * dice.spread(DAMAGE_SPREAD);
        if (critical) {
            damage *= CRITICAL_MULTIPLIER;
        }
        return land(attacker, target, damage * affinity.multiplier(), affinity, critical, log);
    }

    public Outcome blast(Combatant user, Combatant target, DamageType type, int damage, BattleLog log) {
        Affinity affinity = target.profile().affinities().against(type);
        if (affinity == Affinity.IMMUNE) {
            log.record(new BattleEvent.Nullified(target));
            return Outcome.NULLIFIED;
        }
        return land(user, target, damage * affinity.multiplier(), affinity, false, log);
    }

    private Outcome land(Combatant attacker, Combatant target, double damage, Affinity affinity, boolean critical, BattleLog log) {
        int amount = Math.max(1, (int) Math.round(damage));
        if (affinity == Affinity.REFLECT) {
            receive(attacker, amount);
            log.record(new BattleEvent.Reflected(target, attacker, amount));
            reportFall(attacker, log);
            return Outcome.REFLECTED;
        }
        receive(target, amount);
        log.record(new BattleEvent.Damaged(target, amount, critical, affinity));
        reportFall(target, log);
        return critical || affinity == Affinity.WEAK ? Outcome.EXTRA : Outcome.NORMAL;
    }

    private void receive(Combatant combatant, int amount) {
        combatant.takeDamage(amount);
        combatant.gainTp(TP_PER_HIT_TAKEN);
    }

    private void reportFall(Combatant combatant, BattleLog log) {
        if (!combatant.alive()) {
            log.record(new BattleEvent.Fell(combatant));
        }
    }

    private int hitChance(Profile striker, Profile defender, int packBonus) {
        int agilityGap = striker.attributes().agility() - defender.attributes().agility();
        int chance = BASE_HIT + HIT_PER_AGILITY * agilityGap + packBonus;
        return Math.clamp(chance, MIN_HIT, MAX_HIT);
    }

    private int criticalChance(Profile striker) {
        return BASE_CRITICAL + striker.attributes().luck() + striker.gear().critBonus();
    }
}
