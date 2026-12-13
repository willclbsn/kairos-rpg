package kairos.sim;

import kairos.combat.Attack;
import kairos.combat.Battle;
import kairos.combat.BattleResult;
import kairos.combat.Combatant;
import kairos.combat.Profile;
import kairos.combat.Side;
import kairos.content.CharacterClass;
import kairos.content.EnemyType;
import kairos.content.HeroBuild;
import kairos.content.Tier;
import kairos.game.Dice;
import kairos.i18n.Messages;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class Simulation {

    private static final Locale LOCALE = Locale.forLanguageTag("pt-BR");
    private static final int DEFAULT_FIGHTS = 1000;

    private static final List<Scenario> SCENARIOS = List.of(
            new Scenario(EnemyType.WOLF, 3, 1, Tier.POOR),
            new Scenario(EnemyType.BOAR, 1, 1, Tier.POOR),
            new Scenario(EnemyType.FUNGUS, 1, 1, Tier.POOR),
            new Scenario(EnemyType.BANDIT, 1, 2, Tier.POOR),
            new Scenario(EnemyType.SKELETON, 1, 4, Tier.AVERAGE),
            new Scenario(EnemyType.GOBLIN, 3, 4, Tier.AVERAGE),
            new Scenario(EnemyType.SPECTER, 1, 4, Tier.AVERAGE),
            new Scenario(EnemyType.BOSS_1, 1, 4, Tier.AVERAGE));

    private final Messages messages;
    private final Attack attack;
    private final int fights;

    private Simulation(Messages messages, Attack attack, int fights) {
        this.messages = messages;
        this.attack = attack;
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
        Messages messages = Messages.load(LOCALE);
        Attack attack = new Attack(new Dice(new Random(seed)));
        System.out.println(messages.get("sim.title", fights, String.valueOf(seed)));
        new Simulation(messages, attack, fights).run();
    }

    private void run() {
        for (Scenario scenario : SCENARIOS) {
            System.out.println();
            System.out.println(messages.get("sim.scenario",
                    messages.get(scenario.enemy().nameKey()),
                    scenario.count(),
                    scenario.level(),
                    messages.get(scenario.tier().nameKey())));
            for (CharacterClass characterClass : CharacterClass.values()) {
                Profile hero = new HeroBuild(characterClass, scenario.level(), scenario.tier(), scenario.tier()).profile();
                System.out.println(report(characterClass, simulate(hero, scenario)));
            }
        }
    }

    private Tally simulate(Profile hero, Scenario scenario) {
        Tally tally = new Tally();
        for (int i = 0; i < fights; i++) {
            Side heroes = new Side(List.of(new Combatant(hero)), 1, false);
            BattleResult result = new Battle(heroes, scenario.enemies(), attack).fight();
            tally.add(result);
        }
        return tally;
    }

    private String report(CharacterClass characterClass, Tally tally) {
        return messages.get("sim.row",
                String.format(LOCALE, "%-10s", messages.get(characterClass.nameKey())),
                String.format(LOCALE, "%3d%%", Math.round(100.0 * tally.wins / fights)),
                String.format(LOCALE, "%4.1f", (double) tally.rounds / fights),
                String.format(LOCALE, "%3d%%", tally.wins == 0 ? 0 : Math.round(100 * tally.healthOnWins / tally.wins)));
    }

    private static final class Tally {
        private int wins;
        private long rounds;
        private double healthOnWins;

        private void add(BattleResult result) {
            rounds += result.rounds();
            if (result.heroesWon()) {
                wins++;
                healthOnWins += result.heroHealth();
            }
        }
    }
}
