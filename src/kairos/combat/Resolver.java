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

    public Outcome resolve(Action action, Combatant actor, Side own, Side foes) {
        return switch (action) {
            case Action.Attack attack -> attack(actor, attack.target(), own);
            case Action.UseSkill use -> useSkill(actor, use.skill(), use.target(), own, foes);
            case Action.UseItem use -> useItem(actor, use.item(), use.target(), own);
            case Action.Flee attempt -> flee(actor, foes);
        };
    }

    public int escapeChance(Combatant actor, Side foes) {
        if (foes.boss()) {
            return 0;
        }
        int agilityGap = actor.profile().attributes().agility() - foes.highestAgility();
        return Math.clamp(BASE_ESCAPE + ESCAPE_PER_AGILITY * agilityGap, MIN_ESCAPE, MAX_ESCAPE);
    }

    private Outcome attack(Combatant actor, Combatant target, Side own) {
        actor.gainTp(TP_PER_ATTACK);
        return strike.hit(actor, target, DamageType.PHYSICAL, actor.profile().attackPower(), own.packBonus());
    }

    private Outcome useSkill(Combatant actor, Skill skill, Combatant target, Side own, Side foes) {
        actor.pay(skill);
        if (skill.reach() == Reach.ONE) {
            return strike.hit(actor, target, skill.type(), skill.power(), own.packBonus());
        }
        Outcome worst = Outcome.EXTRA;
        for (Combatant each : foes.living()) {
            worst = worst.worse(strike.hit(actor, each, skill.type(), skill.power(), own.packBonus()));
        }
        return worst;
    }

    private Outcome useItem(Combatant actor, Item item, Combatant target, Side own) {
        own.bag().take(item);
        return switch (item.effect()) {
            case ItemEffect.Heal heal -> {
                target.heal(heal.amount());
                yield Outcome.NORMAL;
            }
            case ItemEffect.RestoreMana restore -> {
                target.restoreMana(restore.amount());
                yield Outcome.NORMAL;
            }
            case ItemEffect.Blast blast -> strike.blast(actor, target, blast.type(), blast.damage());
        };
    }

    private Outcome flee(Combatant actor, Side foes) {
        return dice.chance(escapeChance(actor, foes)) ? Outcome.ESCAPED : Outcome.ESCAPE_FAILED;
    }
}
