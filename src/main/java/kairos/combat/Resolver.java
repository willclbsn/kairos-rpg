package kairos.combat;

import kairos.game.Dice;

public final class Resolver {

    private static final int TP_PER_ATTACK = 15;
    private static final int BASE_ESCAPE = 50;
    private static final int ESCAPE_PER_AGILITY = 3;
    private static final int MIN_ESCAPE = 5;
    private static final int MAX_ESCAPE = 95;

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

    public int escapeChance(Combatant actor, Side foes) {
        if (foes.boss()) {
            return 0;
        }
        int agilityGap = actor.profile().attributes().agility() - foes.highestAgility();
        return Math.clamp(BASE_ESCAPE + ESCAPE_PER_AGILITY * agilityGap, MIN_ESCAPE, MAX_ESCAPE);
    }

    private Outcome attack(Combatant actor, Combatant target, Side own, BattleLog log) {
        actor.gainTp(TP_PER_ATTACK);
        return strike.hit(actor, target, DamageType.PHYSICAL, actor.profile().attackPower(), own.packBonus(), log);
    }

    private Outcome useSkill(Combatant actor, Skill skill, Combatant target, Side own, Side foes, BattleLog log) {
        actor.pay(skill);
        if (skill.reach() == Reach.ONE) {
            return strike.hit(actor, target, skill.type(), skill.power(), own.packBonus(), log);
        }
        Outcome worst = Outcome.EXTRA;
        for (Combatant each : foes.living()) {
            worst = worst.worse(strike.hit(actor, each, skill.type(), skill.power(), own.packBonus(), log));
        }
        return worst;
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
