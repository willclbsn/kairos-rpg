package kairos.sim;

import kairos.combat.Bag;
import kairos.combat.Battle;
import kairos.combat.BattleResult;
import kairos.combat.Combatant;
import kairos.combat.EnemyTactic;
import kairos.combat.Resolver;
import kairos.combat.Side;
import kairos.content.CharacterClass;
import kairos.content.EnemyType;
import kairos.content.HeroBuild;
import kairos.content.HeroSkill;
import kairos.content.Rank;
import kairos.content.Tier;
import kairos.game.Dice;
import kairos.i18n.Messages;
import kairos.ui.BattleScreen;
import kairos.ui.InputClosedException;
import kairos.ui.Style;
import kairos.ui.Terminal;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;

public final class Arena {

    private static final Locale LOCALE = Locale.forLanguageTag("pt-BR");
    private static final int MAX_LEVEL = 10;
    private static final int MAX_GROUP = 3;
    private static final int EXIT = 0;
    private static final int REMATCH = 1;
    private static final int NEW_FIGHT = 2;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;
    private final Dice dice;

    private Arena(Terminal terminal, Messages messages, Style style, Dice dice) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
        this.dice = dice;
    }

    public static void main(String[] args) {
        boolean colors = System.getenv("NO_COLOR") == null && !List.of(args).contains("--no-color");
        long seed = new Random().nextLong();
        for (String arg : args) {
            if (arg.startsWith("--seed=")) {
                seed = Long.parseLong(arg.substring("--seed=".length()));
            }
        }
        Messages messages = Messages.load(LOCALE);
        Terminal terminal = new Terminal(System.in, System.out, messages);
        new Arena(terminal, messages, new Style(colors), new Dice(new Random(seed))).run();
    }

    private void run() {
        terminal.show(style.bold("=== " + messages.get("arena.title") + " ==="));
        terminal.show(messages.get("arena.intro"));
        try {
            Optional<Setup> setup = setUp();
            while (setup.isPresent()) {
                fight(setup.get());
                setup = next(setup.get());
            }
        } catch (InputClosedException closed) {
            terminal.blankLine();
        }
        terminal.show(messages.get("menu.goodbye"));
    }

    private Optional<Setup> setUp() {
        terminal.blankLine();
        terminal.show(messages.get("arena.pick-class"));
        CharacterClass[] classes = CharacterClass.values();
        for (int i = 0; i < classes.length; i++) {
            String label = option(i + 1, messages.get(classes[i].nameKey()));
            boolean hasSkills = !HeroSkill.known(classes[i], MAX_LEVEL).isEmpty();
            terminal.show(hasSkills ? label : style.muted(label + " " + messages.get("tag.class-no-skills")));
        }
        terminal.show(option(EXIT, messages.get("menu.exit")));
        int classChoice = read(EXIT, classes.length);
        if (classChoice == EXIT) {
            return Optional.empty();
        }
        terminal.blankLine();
        terminal.show(messages.get("arena.pick-level", MAX_LEVEL));
        int level = read(1, MAX_LEVEL);
        Tier tier = pick("arena.pick-tier", Tier.values(), entry -> messages.get(entry.nameKey()));
        EnemyType enemy = pick("arena.pick-enemy", EnemyType.values(), this::enemyLabel);
        int count = 1;
        if (enemy.rank() == Rank.PACK) {
            terminal.blankLine();
            terminal.show(messages.get("arena.pick-count", MAX_GROUP));
            count = read(1, MAX_GROUP);
        }
        Kit kit = pick("arena.pick-kit", Kit.values(), this::kitLabel);
        return Optional.of(new Setup(classes[classChoice - 1], level, tier, enemy, count, kit));
    }

    private void fight(Setup setup) {
        Resolver resolver = new Resolver(dice);
        BattleScreen screen = new BattleScreen(terminal, messages, style, resolver);
        HeroBuild build = new HeroBuild(setup.characterClass(), setup.level(), setup.tier(), setup.tier());
        Side heroes = Side.heroes(List.of(new Combatant(build.profile())), setup.kit().bag(), screen);
        Side enemies = setup.enemy().group(setup.count(), new EnemyTactic(dice));
        BattleResult result = new Battle(heroes, enemies, resolver, screen).fight();
        terminal.blankLine();
        terminal.show(style.bold(messages.get("battle.ending." + result.ending().name().toLowerCase())));
    }

    private Optional<Setup> next(Setup setup) {
        terminal.blankLine();
        terminal.show(messages.get("arena.next"));
        terminal.show(option(REMATCH, messages.get("arena.rematch")));
        terminal.show(option(NEW_FIGHT, messages.get("arena.new-fight")));
        terminal.show(option(EXIT, messages.get("menu.exit")));
        return switch (read(EXIT, NEW_FIGHT)) {
            case REMATCH -> Optional.of(setup);
            case NEW_FIGHT -> setUp();
            default -> Optional.empty();
        };
    }

    private <T> T pick(String titleKey, T[] options, Function<T, String> label) {
        terminal.blankLine();
        terminal.show(messages.get(titleKey));
        for (int i = 0; i < options.length; i++) {
            terminal.show(option(i + 1, label.apply(options[i])));
        }
        return options[read(1, options.length) - 1];
    }

    private String enemyLabel(EnemyType enemy) {
        String name = messages.get(enemy.nameKey());
        return switch (enemy.rank()) {
            case PACK -> name + " " + messages.get("tag.enemy-pack");
            case BOSS -> name + " " + messages.get("tag.enemy-boss");
            case COMMON -> name;
        };
    }

    private String kitLabel(Kit kit) {
        Bag bag = kit.bag();
        if (bag.items().isEmpty()) {
            return messages.get("arena.no-items");
        }
        List<String> parts = bag.items().stream()
                .map(item -> messages.get("arena.kit-item", bag.count(item), messages.get(item.nameKey())))
                .toList();
        return messages.get("arena.kit-line", messages.get(kit.nameKey()), String.join(", ", parts));
    }

    private String option(int number, String label) {
        return number + " - " + label;
    }

    private int read(int min, int max) {
        return terminal.readNumber(min, max).orElseThrow(InputClosedException::new);
    }

    private record Setup(CharacterClass characterClass, int level, Tier tier, EnemyType enemy, int count, Kit kit) {
    }
}
