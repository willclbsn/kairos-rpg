package kairos.combat;

import kairos.game.Dice;

import java.util.List;

public final class Resolver {

    private static final int TP_PER_ATTACK = 15;
    private static final int BASE_ESCAPE = 50;
    private static final int ESCAPE_PER_AGILITY = 3;
    private static final int ESCAPE_PER_LEVEL = 10;
    private static final int MIN_ESCAPE = 5;
    private static final int MAX_ESCAPE = 95;
    private static final int CONDITION_PER_LUCK = 2;
    private static final int MIN_CONDITION = 5;
    private static final int MAX_CONDITION = 95;
    private static final int PARALYSIS_CHANCE = 50;
    private static final double FOCUS_MULTIPLIER = 2.5;

    private final Dice dice;
    private final Strike strike;

    public Resolver(Dice dice) {
        this.dice = dice;
        this.strike = new Strike(dice);
    }

    public Outcome resolve(Action action, Combatant actor, Side own, Side foes, BattleLog log) {
        return switch (action) {
            case Action.Attack attack -> attack(actor, attack.target(), own, log);
            case Action.UseSkill use -> useSkill(actor, use.skill(), use.target(), own, foes, log);
            case Action.UseItem use -> useItem(actor, use.item(), use.target(), own, log);
            case Action.Flee attempt -> flee(actor, foes, log);
        };
    }

    public boolean losesAction(Combatant actor, BattleLog log) {
        if (actor.has(Condition.SLEEP)) {
            log.record(new BattleEvent.ActionLost(actor, Condition.SLEEP));
            return true;
        }
        if (actor.has(Condition.PARALYSIS) && dice.chance(PARALYSIS_CHANCE)) {
            log.record(new BattleEvent.ActionLost(actor, Condition.PARALYSIS));
            return true;
        }
        return false;
    }

    public int escapeChance(Combatant actor, Side foes) {
        if (foes.boss()) {
            return 0;
        }
        int agilityGap = actor.profile().attributes().agility() - foes.highestAgility();
        int chance = BASE_ESCAPE + ESCAPE_PER_AGILITY * agilityGap + ESCAPE_PER_LEVEL * actor.level(Stat.AGILITY);
        return Math.clamp(chance, MIN_ESCAPE, MAX_ESCAPE);
    }

    public int conditionChance(Combatant actor, Combatant target, int baseChance, boolean againstBoss) {
        int luckGap = actor.profile().attributes().luck() - target.profile().attributes().luck();
        int chance = Math.clamp(baseChance + CONDITION_PER_LUCK * luckGap, MIN_CONDITION, MAX_CONDITION);
        return againstBoss ? chance / 2 : chance;
    }

    private Outcome attack(Combatant actor, Combatant target, Side own, BattleLog log) {
        actor.gainTp(TP_PER_ATTACK);
        return strike.hit(actor, target, DamageType.PHYSICAL, actor.profile().attackPower(), own.packBonus(), log);
    }

    private Outcome useSkill(Combatant actor, Skill skill, Combatant target, Side own, Side foes, BattleLog log) {
        if (actor.has(Condition.SILENCE) && skill.magic()) {
            throw new IllegalStateException("Silenced combatants cannot use " + skill.nameKey());
        }
        actor.pay(skill);
        List<Combatant> targets = switch (skill.reach()) {
            case ONE -> List.of(target);
            case ALL -> foes.living();
            case SELF -> List.of(actor);
        };
        double multiplier = skill.damaging() && skill.magic() && actor.release(Stance.FOCUS) ? FOCUS_MULTIPLIER : 1.0;
        Outcome worst = Outcome.EXTRA;
        for (Combatant each : targets) {
            worst = worst.worse(apply(skill, actor, each, own, foes, multiplier, log));
        }
        return worst;
    }

    private Outcome apply(Skill skill, Combatant actor, Combatant target, Side own, Side foes, double multiplier, BattleLog log) {
        if (!skill.damaging()) {
            return affect(skill.effect(), actor, target, foes, log);
        }
        Outcome outcome = strike.hit(actor, target, skill.type(), skill.power(), own.packBonus(), multiplier, log);
        if ((outcome == Outcome.NORMAL || outcome == Outcome.EXTRA) && target.alive()) {
            affect(skill.effect(), actor, target, foes, log);
        }
        return outcome;
    }

    private Outcome affect(SkillEffect effect, Combatant actor, Combatant target, Side foes, BattleLog log) {
        return switch (effect) {
            case SkillEffect.None none -> Outcome.NORMAL;
            case SkillEffect.Shift shift -> {
                shift(target, shift.stat(), shift.levels(), log);
                yield Outcome.NORMAL;
            }
            case SkillEffect.Inflict inflict -> inflict(actor, target, inflict, foes.boss(), log);
            case SkillEffect.Ready ready -> {
                target.assume(ready.stance());
                log.record(new BattleEvent.Readied(target, ready.stance()));
                yield Outcome.NORMAL;
            }
        };
    }

    private Outcome inflict(Combatant actor, Combatant target, SkillEffect.Inflict inflict, boolean againstBoss, BattleLog log) {
        Condition condition = inflict.condition();
        if (target.immuneTo(condition)) {
            log.record(new BattleEvent.Immune(target, condition));
            return Outcome.NULLIFIED;
        }
        if (!dice.chance(conditionChance(actor, target, inflict.chance(), againstBoss))) {
            log.record(new BattleEvent.Resisted(target, condition));
            return Outcome.NORMAL;
        }
        target.afflict(condition);
        log.record(new BattleEvent.Afflicted(target, condition));
        return Outcome.NORMAL;
    }

    private void shift(Combatant target, Stat stat, int levels, BattleLog log) {
        int level = target.shift(stat, levels);
        log.record(new BattleEvent.LevelChanged(target, stat, level));
    }

    private Outcome useItem(Combatant actor, Item item, Combatant target, Side own, BattleLog log) {
        own.bag().take(item);
        return switch (item.effect()) {
            case ItemEffect.Heal heal -> {
                int before = target.hp();
                target.heal(heal.amount());
                log.record(new BattleEvent.Healed(target, target.hp() - before));
                yield Outcome.NORMAL;
            }
            case ItemEffect.RestoreMana restore -> {
                int before = target.mana();
                target.restoreMana(restore.amount());
                log.record(new BattleEvent.ManaRestored(target, target.mana() - before));
                yield Outcome.NORMAL;
            }
            case ItemEffect.Blast blast -> strike.blast(actor, target, blast.type(), blast.damage(), log);
            case ItemEffect.Cure cure -> {
                target.condition().filter(cure::cures).ifPresent(condition -> {
                    target.cure();
                    log.record(new BattleEvent.Recovered(target, condition));
                });
                yield Outcome.NORMAL;
            }
            case ItemEffect.Boost boost -> {
                shift(target, boost.stat(), 1, log);
                yield Outcome.NORMAL;
            }
        };
    }

    private Outcome flee(Combatant actor, Side foes, BattleLog log) {
        if (dice.chance(escapeChance(actor, foes))) {
            log.record(new BattleEvent.Escaped(actor));
            return Outcome.ESCAPED;
        }
        log.record(new BattleEvent.EscapeFailed(actor));
        return Outcome.ESCAPE_FAILED;
    }
}
