package kairos.sim;

import kairos.combat.Bag;
import kairos.combat.Battle;
import kairos.combat.BattleResult;
import kairos.combat.Combatant;
import kairos.combat.EnemyTactic;
import kairos.combat.Profile;
import kairos.combat.Resolver;
import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Tactic;
import kairos.content.CharacterClass;
import kairos.content.Dungeon;
import kairos.content.EnemyType;
import kairos.content.HeroBuild;
import kairos.content.Tier;
import kairos.game.Dice;
import kairos.i18n.Language;
import kairos.i18n.Messages;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class Simulation {

    private static final int DEFAULT_FIGHTS = 1000;

    private static final List<Scenario> SCENARIOS = List.of(
            new Scenario(EnemyType.WOLF, 3, 1, Tier.POOR, Kit.STARTER),
            new Scenario(EnemyType.BOAR, 1, 1, Tier.POOR, Kit.STARTER),
            new Scenario(EnemyType.FUNGUS, 1, 1, Tier.POOR, Kit.STARTER),
            new Scenario(EnemyType.BANDIT, 1, 2, Tier.POOR, Kit.STARTER),
            new Scenario(EnemyType.SKELETON, 1, 4, Tier.AVERAGE, Kit.DUNGEON),
            new Scenario(EnemyType.GOBLIN, 3, 4, Tier.AVERAGE, Kit.DUNGEON),
            new Scenario(EnemyType.SPECTER, 1, 4, Tier.AVERAGE, Kit.DUNGEON),
            new Scenario(EnemyType.BOSS_1, 1, 4, Tier.AVERAGE, Kit.DUNGEON));

    private static final List<DungeonRun> RUNS = List.of(
            new DungeonRun(Dungeon.DUNGEON_1, 4, Tier.AVERAGE, Kit.DUNGEON),
            new DungeonRun(Dungeon.DUNGEON_1, 5, Tier.AVERAGE, Kit.DUNGEON));

    private final Messages messages;
    private final Locale locale;
    private final Dice dice;
    private final Resolver resolver;
    private final Tactic enemyTactic;
    private final Tactic player = new SimulatedPlayer();
    private final int fights;

    private Simulation(Messages messages, Dice dice, int fights) {
        this.messages = messages;
        this.locale = messages.language().locale();
        this.dice = dice;
        this.resolver = new Resolver(dice);
        this.enemyTactic = new EnemyTactic(dice);
        this.fights = fights;
    }

    public static void main(String[] args) {
        int fights = DEFAULT_FIGHTS;
        long seed = new Random().nextLong();
        for (String arg : args) {
            if (arg.startsWith("--fights=")) {
                fights = Integer.parseInt(arg.substring("--fights=".length()));
            } else if (arg.startsWith("--seed=")) {
                seed = Long.parseLong(arg.substring("--seed=".length()));
            }
        }
        Messages messages = Messages.load(Language.system());
        System.out.println(messages.get("sim.title", fights, String.valueOf(seed)));
        new Simulation(messages, new Dice(new Random(seed)), fights).run();
    }

    private void run() {
        for (Scenario scenario : SCENARIOS) {
            System.out.println();
            System.out.println(messages.get("sim.scenario",
                    messages.get(scenario.enemy().nameKey()),
                    scenario.count(),
                    scenario.level(),
                    messages.get(scenario.tier().nameKey()),
                    messages.get(scenario.kit().nameKey())));
            for (CharacterClass characterClass : CharacterClass.values()) {
                Profile hero = new HeroBuild(characterClass, scenario.level(), scenario.tier(), scenario.tier()).profile();
                System.out.println(fightRow(characterClass, fight(hero, scenario)));
            }
        }
        for (DungeonRun run : RUNS) {
            System.out.println();
            System.out.println(messages.get("sim.run",
                    messages.get(run.dungeon().nameKey()),
                    run.level(),
                    messages.get(run.tier().nameKey()),
                    messages.get(run.kit().nameKey())));
            for (CharacterClass characterClass : CharacterClass.values()) {
                Profile hero = new HeroBuild(characterClass, run.level(), run.tier(), run.tier()).profile();
                System.out.println(runRow(characterClass, explore(hero, run)));
            }
        }
    }

    private Tally fight(Profile hero, Scenario scenario) {
        Tally tally = new Tally();
        for (int i = 0; i < fights; i++) {
            Combatant combatant = new Combatant(hero);
            Bag bag = scenario.kit().bag();
            int carried = bag.total();
            Side heroes = Side.heroes(List.of(combatant), bag, player);
            BattleResult result = new Battle(heroes, scenario.enemy().group(scenario.count(), enemyTactic), resolver).fight();
            tally.count(result.rounds());
            if (result.won()) {
                tally.win(combatant, carried - bag.total());
            }
        }
        return tally;
    }

    private Tally explore(Profile hero, DungeonRun run) {
        Tally tally = new Tally();
        Dungeon dungeon = run.dungeon();
        for (int i = 0; i < fights; i++) {
            Combatant combatant = new Combatant(hero);
            Bag bag = run.kit().bag();
            int carried = bag.total();
            Side heroes = Side.heroes(List.of(combatant), bag, player);
            boolean alive = true;
            for (int encounter = 0; encounter < dungeon.encounters() && alive; encounter++) {
                EnemyType enemy = dungeon.rollEncounter(dice);
                alive = new Battle(heroes, enemy.group(enemy.rollGroupSize(dice), enemyTactic), resolver).fight().won();
            }
            if (!alive) {
                tally.earlyLoss();
                continue;
            }
            if (new Battle(heroes, dungeon.boss().group(1, enemyTactic), resolver).fight().won()) {
                tally.win(combatant, carried - bag.total());
            }
        }
        return tally;
    }

    private String fightRow(CharacterClass characterClass, Tally tally) {
        return messages.get("sim.row",
                name(characterClass),
                percent((double) tally.wins / fights),
                String.format(locale, "%4.1f", (double) tally.rounds / fights),
                healthColumn(tally),
                manaColumn(characterClass, tally),
                itemsColumn(tally));
    }

    private String runRow(CharacterClass characterClass, Tally tally) {
        return messages.get("sim.run-row",
                name(characterClass),
                percent((double) tally.wins / fights),
                percent((double) tally.earlyLosses / fights),
                healthColumn(tally),
                manaColumn(characterClass, tally),
                itemsColumn(tally));
    }

    private String name(CharacterClass characterClass) {
        return String.format(locale, "%-10s", messages.get(characterClass.nameKey()));
    }

    private String healthColumn(Tally tally) {
        if (tally.wins == 0) {
            return String.format(locale, "%4s", none());
        }
        return percent(tally.health / tally.wins);
    }

    private String manaColumn(CharacterClass characterClass, Tally tally) {
        if (characterClass.resource() != Resource.MANA || tally.wins == 0) {
            return String.format(locale, "%4s", none());
        }
        return percent(tally.mana / tally.wins);
    }

    private String itemsColumn(Tally tally) {
        if (tally.wins == 0) {
            return String.format(locale, "%3s", none());
        }
        return String.format(locale, "%3.1f", (double) tally.items / tally.wins);
    }

    private String percent(double ratio) {
        return String.format(locale, "%3d%%", Math.round(100 * ratio));
    }

    private String none() {
        return messages.get("sim.none");
    }

    private static final class Tally {
        private int wins;
        private int earlyLosses;
        private long rounds;
        private double health;
        private double mana;
        private int items;

        private void count(int fightRounds) {
            rounds += fightRounds;
        }

        private void win(Combatant hero, int itemsUsed) {
            wins++;
            health += (double) hero.hp() / hero.profile().maxHp();
            if (hero.profile().maxMana() > 0) {
                mana += (double) hero.mana() / hero.profile().maxMana();
            }
            items += itemsUsed;
        }

        private void earlyLoss() {
            earlyLosses++;
        }
    }
}
