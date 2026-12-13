package kairos.ui;

import kairos.combat.Action;
import kairos.combat.Affinity;
import kairos.combat.Bag;
import kairos.combat.BattleEvent;
import kairos.combat.BattleLog;
import kairos.combat.Combatant;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.Reach;
import kairos.combat.Resolver;
import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.combat.Tactic;
import kairos.i18n.Messages;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class BattleScreen implements Tactic, BattleLog {

    private static final int BACK = 0;
    private static final int ATTACK = 1;
    private static final int SKILL = 2;
    private static final int ITEM = 3;
    private static final int FLEE = 4;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;
    private final Resolver resolver;
    private final Map<Combatant, String> names = new IdentityHashMap<>();
    private Side heroes;
    private String icons = "";

    public BattleScreen(Terminal terminal, Messages messages, Style style, Resolver resolver) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
        this.resolver = resolver;
    }

    @Override
    public void record(BattleEvent event) {
        switch (event) {
            case BattleEvent.Started started -> introduce(started.heroes(), started.enemies());
            case BattleEvent.RoundStarted round -> {
                terminal.blankLine();
                terminal.show(style.bold(messages.get("battle.round", round.round())));
            }
            case BattleEvent.PhaseStarted phase ->
                    terminal.show(style.bold(messages.get(phase.side() == heroes ? "battle.player-phase" : "battle.enemy-phase")));
            case BattleEvent.TurnsLeft turns -> icons = icons(turns.full(), turns.blinking());
            case BattleEvent.Acted acted -> terminal.show(action(acted.actor(), acted.action()));
            case BattleEvent.Damaged damaged -> terminal.show(damage(damaged));
            case BattleEvent.Missed missed -> terminal.show(messages.get("battle.missed", name(missed.target())));
            case BattleEvent.Nullified nullified -> terminal.show(messages.get("battle.nullified", name(nullified.target())));
            case BattleEvent.Reflected reflected -> terminal.show(messages.get("battle.reflected",
                    name(reflected.target()), name(reflected.attacker()), reflected.amount()));
            case BattleEvent.Healed healed -> terminal.show(messages.get("battle.healed", name(healed.target()), healed.amount()));
            case BattleEvent.ManaRestored restored ->
                    terminal.show(messages.get("battle.mana-restored", name(restored.target()), restored.amount()));
            case BattleEvent.EscapeFailed failed -> terminal.show(messages.get("battle.escape-failed"));
            case BattleEvent.Escaped escaped -> terminal.show(messages.get("battle.escaped"));
            case BattleEvent.Fell fell -> terminal.show(style.bold(messages.get("battle.fell", name(fell.combatant()))));
        }
    }

    @Override
    public Action choose(Combatant actor, Side own, Side foes) {
        showStatus(actor, foes);
        while (true) {
            showMenu(actor, own, foes);
            Optional<Action> action = switch (read(ATTACK, FLEE)) {
                case ATTACK -> pickTarget(foes).map(Action.Attack::new);
                case SKILL -> pickSkill(actor, foes);
                case ITEM -> pickItem(actor, own, foes);
                default -> flee(foes);
            };
            if (action.isPresent()) {
                return action.get();
            }
        }
    }

    private void introduce(Side heroes, Side enemies) {
        this.heroes = heroes;
        names.clear();
        heroes.living().forEach(hero -> names.put(hero, messages.get(hero.profile().nameKey())));
        List<Combatant> foes = enemies.living();
        Map<String, Integer> seen = new HashMap<>();
        for (Combatant foe : foes) {
            String key = foe.profile().nameKey();
            long sameKind = foes.stream().filter(other -> other.profile().nameKey().equals(key)).count();
            String name = messages.get(key);
            if (sameKind > 1) {
                int index = seen.merge(key, 1, Integer::sum) - 1;
                name = name + " " + (char) ('A' + index);
            }
            names.put(foe, name);
        }
        terminal.blankLine();
        String appear = foes.size() == 1 ? "battle.appear-one" : "battle.appear-many";
        terminal.show(style.bold(messages.get(appear, joined(foes.stream().map(this::name).toList()))));
        terminal.show(style.muted(messages.get("battle.legend")));
    }

    private void showStatus(Combatant actor, Side foes) {
        List<Combatant> shown = new ArrayList<>(foes.living());
        shown.add(actor);
        int width = shown.stream().mapToInt(combatant -> name(combatant).length()).max().orElse(0);
        for (Combatant foe : foes.living()) {
            terminal.show(messages.get("battle.status-enemy", pad(name(foe), width), foe.hp(), foe.profile().maxHp()));
        }
        terminal.show(heroStatus(actor, pad(name(actor), width)));
        terminal.show(messages.get("battle.status-turns", icons));
    }

    private String heroStatus(Combatant hero, String name) {
        int maxHp = hero.profile().maxHp();
        return switch (hero.profile().resource()) {
            case MANA -> messages.get("battle.status-hero-mana", name, hero.hp(), maxHp, hero.mana(), hero.profile().maxMana());
            case TP -> messages.get("battle.status-hero-tp", name, hero.hp(), maxHp, hero.tp());
            case NONE -> messages.get("battle.status-hero", name, hero.hp(), maxHp);
        };
    }

    private void showMenu(Combatant actor, Side own, Side foes) {
        terminal.show(messages.get("battle.menu-title", name(actor)));
        terminal.show(option(ATTACK, messages.get("battle.menu-attack")));
        terminal.show(choice(SKILL, messages.get("battle.menu-skill"), !actor.profile().skills().isEmpty(), "tag.no-skills"));
        terminal.show(choice(ITEM, messages.get("battle.menu-item"), !own.bag().items().isEmpty(), "tag.no-items"));
        if (foes.boss()) {
            terminal.show(choice(FLEE, messages.get("battle.menu-flee-boss"), false, "tag.boss-escape"));
        } else {
            terminal.show(option(FLEE, messages.get("battle.menu-flee", resolver.escapeChance(actor, foes))));
        }
    }

    private Optional<Combatant> pickTarget(Side foes) {
        List<Combatant> targets = foes.living();
        if (targets.size() == 1) {
            return Optional.of(targets.getFirst());
        }
        terminal.show(messages.get("battle.pick-target"));
        for (int i = 0; i < targets.size(); i++) {
            Combatant target = targets.get(i);
            terminal.show(option(i + 1, messages.get("battle.target-line", name(target), target.hp(), target.profile().maxHp())));
        }
        terminal.show(option(BACK, messages.get("menu.back")));
        int choice = read(BACK, targets.size());
        return choice == BACK ? Optional.empty() : Optional.of(targets.get(choice - 1));
    }

    private Optional<Action> pickSkill(Combatant actor, Side foes) {
        List<Skill> skills = actor.profile().skills();
        if (skills.isEmpty()) {
            terminal.show(messages.get("error.no-skills"));
            return Optional.empty();
        }
        terminal.show(messages.get("battle.pick-skill"));
        for (int i = 0; i < skills.size(); i++) {
            Skill skill = skills.get(i);
            terminal.show(choice(i + 1, describe(skill), actor.canAfford(skill), shortage(skill, "tag")));
        }
        terminal.show(option(BACK, messages.get("menu.back")));
        int choice = read(BACK, skills.size());
        if (choice == BACK) {
            return Optional.empty();
        }
        Skill skill = skills.get(choice - 1);
        if (!actor.canAfford(skill)) {
            terminal.show(messages.get(shortage(skill, "error")));
            return Optional.empty();
        }
        if (skill.reach() == Reach.ALL) {
            return Optional.of(new Action.UseSkill(skill, foes.living().getFirst()));
        }
        return pickTarget(foes).map(target -> new Action.UseSkill(skill, target));
    }

    private Optional<Action> pickItem(Combatant actor, Side own, Side foes) {
        Bag bag = own.bag();
        List<Item> items = bag.items();
        if (items.isEmpty()) {
            terminal.show(messages.get("error.no-items"));
            return Optional.empty();
        }
        terminal.show(messages.get("battle.pick-item"));
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            String label = messages.get("battle.item-line", messages.get(item.nameKey()), bag.count(item), effect(item));
            terminal.show(choice(i + 1, label, useful(actor, item), "tag.no-effect"));
        }
        terminal.show(option(BACK, messages.get("menu.back")));
        int choice = read(BACK, items.size());
        if (choice == BACK) {
            return Optional.empty();
        }
        Item item = items.get(choice - 1);
        if (!useful(actor, item)) {
            terminal.show(messages.get("error.no-effect"));
            return Optional.empty();
        }
        if (item.effect() instanceof ItemEffect.Blast) {
            return pickTarget(foes).map(target -> new Action.UseItem(item, target));
        }
        return Optional.of(new Action.UseItem(item, actor));
    }

    private Optional<Action> flee(Side foes) {
        if (foes.boss()) {
            terminal.show(messages.get("error.no-escape"));
            return Optional.empty();
        }
        return Optional.of(new Action.Flee());
    }

    private String action(Combatant actor, Action action) {
        String who = name(actor);
        return switch (action) {
            case Action.Attack attack -> messages.get("battle.act-attack", icons, who, name(attack.target()));
            case Action.UseSkill use -> use.skill().reach() == Reach.ALL
                    ? messages.get("battle.act-skill-all", icons, who, messages.get(use.skill().nameKey()))
                    : messages.get("battle.act-skill", icons, who, messages.get(use.skill().nameKey()), name(use.target()));
            case Action.UseItem use -> use.target() == actor
                    ? messages.get("battle.act-item", icons, who, messages.get(use.item().nameKey()))
                    : messages.get("battle.act-item-on", icons, who, messages.get(use.item().nameKey()), name(use.target()));
            case Action.Flee attempt -> messages.get("battle.act-flee", icons, who);
        };
    }

    private String damage(BattleEvent.Damaged damaged) {
        StringBuilder line = new StringBuilder(messages.get("battle.damaged", name(damaged.target()), damaged.amount()));
        if (damaged.critical()) {
            line.append(' ').append(style.bold(messages.get("battle.critical")));
        }
        if (damaged.affinity() == Affinity.WEAK) {
            line.append(' ').append(style.bold(messages.get("battle.weak")));
        } else if (damaged.affinity() == Affinity.RESIST) {
            line.append(' ').append(messages.get("battle.resisted"));
        }
        return line.toString();
    }

    private String describe(Skill skill) {
        return messages.get("battle.skill-line",
                messages.get(skill.nameKey()),
                messages.get("type." + skill.type().name().toLowerCase()),
                messages.get("reach." + skill.reach().name().toLowerCase()),
                skill.power(),
                messages.get(skill.resource() == Resource.MANA ? "cost.mana" : "cost.tp", skill.cost()));
    }

    private String effect(Item item) {
        return switch (item.effect()) {
            case ItemEffect.Heal heal -> messages.get("effect.heal", heal.amount());
            case ItemEffect.RestoreMana restore -> messages.get("effect.mana", restore.amount());
            case ItemEffect.Blast blast ->
                    messages.get("effect.blast", blast.damage(), messages.get("type." + blast.type().name().toLowerCase()));
        };
    }

    private boolean useful(Combatant actor, Item item) {
        return !(item.effect() instanceof ItemEffect.RestoreMana) || actor.profile().maxMana() > 0;
    }

    private String shortage(Skill skill, String prefix) {
        return prefix + (skill.resource() == Resource.MANA ? ".no-mana" : ".no-tp");
    }

    private String icons(int full, int blinking) {
        String line = messages.get("turn.full").repeat(full);
        if (blinking > 0) {
            line += style.bold(messages.get("turn.blinking").repeat(blinking));
        }
        return line;
    }

    private String joined(List<String> parts) {
        if (parts.size() == 1) {
            return parts.getFirst();
        }
        String head = String.join(", ", parts.subList(0, parts.size() - 1));
        return head + " " + messages.get("word.and") + " " + parts.getLast();
    }

    private String name(Combatant combatant) {
        return names.getOrDefault(combatant, messages.get(combatant.profile().nameKey()));
    }

    private String pad(String text, int width) {
        return String.format("%-" + width + "s", text);
    }

    private String option(int number, String label) {
        return number + " - " + label;
    }

    private String choice(int number, String label, boolean available, String tagKey) {
        if (available) {
            return option(number, label);
        }
        return style.muted(option(number, label) + " " + messages.get(tagKey));
    }

    private int read(int min, int max) {
        return terminal.readNumber(min, max).orElseThrow(InputClosedException::new);
    }
}
