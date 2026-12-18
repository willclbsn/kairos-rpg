package kairos.combat;

import kairos.game.Dice;

public final class Strike {

    private static final int BASE_HIT = 95;
    private static final int HIT_PER_AGILITY = 2;
    private static final int HIT_PER_LEVEL = 10;
    private static final int MIN_HIT = 50;
    private static final int MAX_HIT = 99;
    private static final int BASE_CRITICAL = 5;
    private static final int DEFENSE_OFFSET = 10;
    private static final double DAMAGE_SPREAD = 0.10;
    private static final double CRITICAL_MULTIPLIER = 1.5;
    private static final double LEVEL_STEP = 0.25;
    private static final double GUARD_MULTIPLIER = 0.5;
    private static final int COUNTER_POWER = 20;
    private static final int TP_PER_HIT_TAKEN = 10;

    private final Dice dice;

    public Strike(Dice dice) {
        this.dice = dice;
    }

    public static double baseDamage(int power, double attack, int defense) {
        return power * attack / (defense + DEFENSE_OFFSET);
    }

    public static double levelMultiplier(Combatant attacker, Combatant target) {
        return (1 + LEVEL_STEP * attacker.level(Stat.ATTACK)) * (1 - LEVEL_STEP * target.level(Stat.DEFENSE));
    }

    public Outcome hit(Combatant attacker, Combatant target, DamageType type, int power, int packBonus, BattleLog log) {
        return hit(attacker, target, type, power, packBonus, 1.0, log);
    }

    public Outcome hit(Combatant attacker, Combatant target, DamageType type, int power, int packBonus,
                       double multiplier, BattleLog log) {
        Outcome outcome = strike(attacker, target, type, power, packBonus, multiplier, log);
        boolean landed = outcome == Outcome.NORMAL || outcome == Outcome.EXTRA;
        if (landed && type.physical() && target.holds(Stance.COUNTER) && target.alive() && attacker.alive()) {
            log.record(new BattleEvent.Countered(target, attacker));
            strike(target, attacker, DamageType.PHYSICAL, COUNTER_POWER, 0, 1.0, log);
        }
        return outcome;
    }

    public Outcome blast(Combatant user, Combatant target, DamageType type, int damage, BattleLog log) {
        Affinity affinity = target.profile().affinities().against(type);
        if (affinity == Affinity.IMMUNE) {
            log.record(new BattleEvent.Nullified(target));
            return Outcome.NULLIFIED;
        }
        return land(user, target, damage * affinity.multiplier(), affinity, false, log);
    }

    public int hitChance(Combatant attacker, Combatant target, int packBonus) {
        int agilityGap = attacker.profile().attributes().agility() - target.profile().attributes().agility();
        int levelGap = attacker.level(Stat.AGILITY) - target.level(Stat.AGILITY);
        int chance = BASE_HIT + HIT_PER_AGILITY * agilityGap + HIT_PER_LEVEL * levelGap + packBonus;
        return Math.clamp(chance, MIN_HIT, MAX_HIT);
    }

    private Outcome strike(Combatant attacker, Combatant target, DamageType type, int power, int packBonus,
                           double multiplier, BattleLog log) {
        boolean asleep = target.has(Condition.SLEEP);
        if (!asleep && !dice.chance(hitChance(attacker, target, packBonus))) {
            log.record(new BattleEvent.Missed(target));
            return Outcome.MISS;
        }
        Profile striker = attacker.profile();
        Affinity affinity = target.profile().affinities().against(type);
        if (affinity == Affinity.IMMUNE) {
            log.record(new BattleEvent.Nullified(target));
            return Outcome.NULLIFIED;
        }
        boolean critical = type.physical() && (asleep || dice.chance(criticalChance(striker)));
        double attack = striker.attackWith(type) * (1 + packBonus / 100.0);
        double damage = baseDamage(power, attack, target.profile().defense()) * dice.spread(DAMAGE_SPREAD)
                * multiplier * levelMultiplier(attacker, target);
        if (critical) {
            damage *= CRITICAL_MULTIPLIER;
        }
        return land(attacker, target, damage * affinity.multiplier(), affinity, critical, log);
    }

    private Outcome land(Combatant attacker, Combatant target, double damage, Affinity affinity, boolean critical, BattleLog log) {
        Combatant receiver = affinity == Affinity.REFLECT ? attacker : target;
        double received = receiver.holds(Stance.GUARD) ? damage * GUARD_MULTIPLIER : damage;
        int amount = Math.max(1, (int) Math.round(received));
        receive(receiver, amount);
        if (affinity == Affinity.REFLECT) {
            log.record(new BattleEvent.Reflected(target, attacker, amount));
        } else {
            log.record(new BattleEvent.Damaged(target, amount, critical, affinity));
        }
        if (!receiver.alive()) {
            log.record(new BattleEvent.Fell(receiver));
        } else if (receiver.has(Condition.SLEEP)) {
            receiver.cure();
            log.record(new BattleEvent.Recovered(receiver, Condition.SLEEP));
        }
        if (affinity == Affinity.REFLECT) {
            return Outcome.REFLECTED;
        }
        return critical || affinity == Affinity.WEAK ? Outcome.EXTRA : Outcome.NORMAL;
    }

    private void receive(Combatant combatant, int amount) {
        combatant.takeDamage(amount);
        combatant.gainTp(TP_PER_HIT_TAKEN);
    }

    private int criticalChance(Profile striker) {
        return BASE_CRITICAL + striker.attributes().luck() + striker.gear().critBonus();
    }
}
