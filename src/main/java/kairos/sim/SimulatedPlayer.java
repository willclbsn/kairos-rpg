package kairos.sim;

import kairos.combat.Action;
import kairos.combat.Affinity;
import kairos.combat.Bag;
import kairos.combat.Combatant;
import kairos.combat.Condition;
import kairos.combat.DamageType;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.Reach;
import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.combat.SkillEffect;
import kairos.combat.Stance;
import kairos.combat.Strike;
import kairos.combat.Tactic;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.ToIntFunction;

public final class SimulatedPlayer implements Tactic {

    private static final double HEAL_BELOW = 0.35;
    private static final double EXTRA_ACTION_VALUE = 1.5;

    @Override
    public Action choose(Combatant actor, Side own, Side foes) {
        Bag bag = own.bag();
        if (actor.hp() < actor.profile().maxHp() * HEAL_BELOW) {
            Optional<Item> potion = bestFit(bag, actor.profile().maxHp() - actor.hp(), SimulatedPlayer::healing);
            if (potion.isPresent()) {
                return new Action.UseItem(potion.get(), actor);
            }
            Optional<Skill> guard = support(actor, new SkillEffect.Ready(Stance.GUARD));
            if (guard.isPresent() && !actor.holds(Stance.GUARD)) {
                return new Action.UseSkill(guard.get(), actor);
            }
        }
        Optional<Item> cure = cure(actor, bag);
        if (cure.isPresent()) {
            return new Action.UseItem(cure.get(), actor);
        }
        if (outOfMana(actor)) {
            Optional<Item> potion = bestFit(bag, actor.profile().maxMana() - actor.mana(), SimulatedPlayer::mana);
            if (potion.isPresent()) {
                return new Action.UseItem(potion.get(), actor);
            }
        }
        if (foes.boss()) {
            Optional<Action> preparation = prepare(actor);
            if (preparation.isPresent()) {
                return preparation.get();
            }
        }
        return bestOffense(actor, own, foes);
    }

    private Optional<Item> cure(Combatant actor, Bag bag) {
        Optional<Condition> condition = actor.condition();
        if (condition.isEmpty() || condition.get() == Condition.SILENCE && !castsSpells(actor)) {
            return Optional.empty();
        }
        return bag.items().stream()
                .filter(item -> item.effect() instanceof ItemEffect.Cure cure && cure.cures(condition.get()))
                .min(Comparator.comparingInt(item -> ((ItemEffect.Cure) item.effect()).conditions().size()));
    }

    private Optional<Action> prepare(Combatant actor) {
        Optional<Skill> counter = support(actor, new SkillEffect.Ready(Stance.COUNTER));
        if (counter.isPresent() && !actor.holds(Stance.COUNTER)) {
            return Optional.of(new Action.UseSkill(counter.get(), actor));
        }
        if (actor.holds(Stance.FOCUS)) {
            return Optional.empty();
        }
        Optional<Skill> focus = support(actor, new SkillEffect.Ready(Stance.FOCUS));
        boolean spellAfter = focus.isPresent() && actor.profile().skills().stream()
                .anyMatch(spell -> spell.damaging() && spell.magic() && actor.mana() >= focus.get().cost() + spell.cost());
        return spellAfter ? Optional.of(new Action.UseSkill(focus.get(), actor)) : Optional.empty();
    }

    private Optional<Skill> support(Combatant actor, SkillEffect effect) {
        return actor.profile().skills().stream()
                .filter(skill -> skill.effect().equals(effect) && usable(actor, skill))
                .findFirst();
    }

    private boolean usable(Combatant actor, Skill skill) {
        return actor.canAfford(skill) && !(actor.has(Condition.SILENCE) && skill.magic());
    }

    private boolean castsSpells(Combatant actor) {
        return actor.profile().skills().stream().anyMatch(Skill::magic);
    }

    private Action bestOffense(Combatant actor, Side own, Side foes) {
        List<Combatant> targets = foes.living();
        Choice choice = new Choice();
        for (Combatant target : targets) {
            choice.offer(new Action.Attack(target), value(actor, target, DamageType.PHYSICAL, actor.profile().attackPower()));
        }
        for (Skill skill : actor.profile().skills()) {
            if (!skill.damaging() || !usable(actor, skill)) {
                continue;
            }
            if (skill.reach() == Reach.ALL) {
                choice.offer(new Action.UseSkill(skill, targets.getFirst()), areaValue(actor, targets, skill));
                continue;
            }
            for (Combatant target : targets) {
                choice.offer(new Action.UseSkill(skill, target), value(actor, target, skill.type(), skill.power()));
            }
        }
        if (foes.boss()) {
            for (Item item : own.bag().items()) {
                if (item.effect() instanceof ItemEffect.Blast blast) {
                    for (Combatant target : targets) {
                        choice.offer(new Action.UseItem(item, target), blastValue(target, blast));
                    }
                }
            }
        }
        return choice.best(new Action.Attack(targets.getFirst()));
    }

    private double value(Combatant actor, Combatant target, DamageType type, int power) {
        Affinity affinity = target.profile().affinities().against(type);
        if (affinity.blocks()) {
            return Double.NEGATIVE_INFINITY;
        }
        double damage = Strike.baseDamage(power, actor.profile().attackWith(type), target.profile().defense());
        return worth(damage * affinity.multiplier(), target, affinity);
    }

    private double areaValue(Combatant actor, List<Combatant> targets, Skill skill) {
        double total = 0;
        boolean allWeak = true;
        for (Combatant target : targets) {
            Affinity affinity = target.profile().affinities().against(skill.type());
            if (affinity.blocks()) {
                return Double.NEGATIVE_INFINITY;
            }
            double damage = Strike.baseDamage(skill.power(), actor.profile().attackWith(skill.type()), target.profile().defense());
            total += Math.min(damage * affinity.multiplier(), target.hp());
            allWeak &= affinity == Affinity.WEAK;
        }
        return allWeak ? total * EXTRA_ACTION_VALUE : total;
    }

    private double blastValue(Combatant target, ItemEffect.Blast blast) {
        Affinity affinity = target.profile().affinities().against(blast.type());
        if (affinity.blocks()) {
            return Double.NEGATIVE_INFINITY;
        }
        return worth(blast.damage() * affinity.multiplier(), target, affinity);
    }

    private double worth(double damage, Combatant target, Affinity affinity) {
        double useful = Math.min(damage, target.hp());
        return affinity == Affinity.WEAK ? useful * EXTRA_ACTION_VALUE : useful;
    }

    private boolean outOfMana(Combatant actor) {
        List<Skill> skills = actor.profile().skills();
        return actor.profile().resource() == Resource.MANA
                && !skills.isEmpty()
                && skills.stream().noneMatch(actor::canAfford);
    }

    private Optional<Item> bestFit(Bag bag, int missing, ToIntFunction<ItemEffect> restores) {
        Comparator<Item> useful = Comparator.comparingInt(item -> Math.min(restores.applyAsInt(item.effect()), missing));
        Comparator<Item> lessWaste = Comparator.comparingInt(item -> -restores.applyAsInt(item.effect()));
        return bag.items().stream()
                .filter(item -> restores.applyAsInt(item.effect()) > 0)
                .max(useful.thenComparing(lessWaste));
    }

    private static int healing(ItemEffect effect) {
        return effect instanceof ItemEffect.Heal heal ? heal.amount() : 0;
    }

    private static int mana(ItemEffect effect) {
        return effect instanceof ItemEffect.RestoreMana restore ? restore.amount() : 0;
    }

    private static final class Choice {
        private Action action;
        private double value = Double.NEGATIVE_INFINITY;

        private void offer(Action candidate, double candidateValue) {
            if (candidateValue > value) {
                action = candidate;
                value = candidateValue;
            }
        }

        private Action best(Action fallback) {
            return action == null ? fallback : action;
        }
    }
}
