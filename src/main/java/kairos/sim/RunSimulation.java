package kairos.sim;

import kairos.combat.BattleLog;
import kairos.content.CharacterClass;
import kairos.content.Dungeon;
import kairos.game.Activity;
import kairos.game.Dice;
import kairos.game.Expedition;
import kairos.game.GameLog;
import kairos.game.Hero;
import kairos.game.Run;
import kairos.i18n.Language;
import kairos.i18n.Messages;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;

public final class RunSimulation {

    private static final int DEFAULT_RUNS = 2000;
    private static final int READY_BY = 12;
    private static final List<CharacterClass> CLASSES = List.of(CharacterClass.WARRIOR, CharacterClass.MAGE);

    private final Messages messages;
    private final Locale locale;
    private final Dice dice;
    private final int runs;
    private final int recommended = Dungeon.DUNGEON_1.recommendedLevel();

    private RunSimulation(Messages messages, Dice dice, int runs) {
        this.messages = messages;
        this.locale = messages.language().locale();
        this.dice = dice;
        this.runs = runs;
    }

    public static void main(String[] args) {
        int runs = DEFAULT_RUNS;
        long seed = new Random().nextLong();
        for (String arg : args) {
            if (arg.startsWith("--runs=")) {
                runs = Integer.parseInt(arg.substring("--runs=".length()));
            } else if (arg.startsWith("--seed=")) {
                seed = Long.parseLong(arg.substring("--seed=".length()));
            }
        }
        Messages messages = Messages.load(Language.system());
        System.out.println(messages.get("sim.runs.title", runs, String.valueOf(seed)));
        new RunSimulation(messages, new Dice(new Random(seed)), runs).run();
    }

    private void run() {
        List<RunPlayer> players = List.of(
                new RunPlayer(PlayStyle.ATTENTIVE, recommended),
                new RunPlayer(PlayStyle.ATTENTIVE, recommended + 1),
                new RunPlayer(PlayStyle.MASHER, recommended + 1),
                new RunPlayer(PlayStyle.CARELESS, recommended));
        for (CharacterClass characterClass : CLASSES) {
            for (RunPlayer player : players) {
                Tally tally = new Tally();
                for (int i = 0; i < runs; i++) {
                    play(characterClass, player, tally);
                }
                report(characterClass, player, tally);
            }
        }
    }

    private void play(CharacterClass characterClass, RunPlayer player, Tally tally) {
        Run run = new Run(Hero.start(characterClass), dice, player.tactic(), BattleLog.silent());
        Optional<Integer> readyDay = Optional.empty();
        Optional<Integer> goalDay = Optional.empty();
        boolean delved = false;
        while (!run.over()) {
            player.prepare(run);
            if (player.wantsDungeon(run)) {
                player.stockUp(run);
                if (!delved) {
                    tally.firstVisit(run);
                }
                Visit visit = delve(run, player);
                if (!delved) {
                    tally.firstOutcome(visit);
                    delved = true;
                }
            } else {
                Optional<Activity> activity = player.next(run);
                while (activity.isPresent() && !run.over()) {
                    run.perform(activity.get(), GameLog.silent());
                    player.spendPoints(run.hero());
                    activity = player.next(run);
                }
                if (readyDay.isEmpty() && run.hero().level() >= recommended) {
                    readyDay = Optional.of(run.day());
                }
                if (goalDay.isEmpty() && run.hero().level() >= player.entryLevel()) {
                    goalDay = Optional.of(run.day());
                }
            }
            if (!run.over()) {
                run.spendNight(player.lodging(run), GameLog.silent());
            }
        }
        tally.end(run, readyDay, goalDay, delved);
    }

    private Visit delve(Run run, RunPlayer player) {
        Expedition expedition = run.enter(run.finalDungeon());
        while (!expedition.finished()) {
            expedition.advance(GameLog.silent());
            if (!expedition.finished() && !player.pressOn(run, expedition)) {
                expedition.leave();
            }
        }
        if (run.won()) {
            return Visit.WON;
        }
        return run.hero().alive() ? Visit.LEFT : Visit.DIED;
    }

    private void report(CharacterClass characterClass, RunPlayer player, Tally tally) {
        System.out.println();
        System.out.println(messages.get("sim.runs.profile", messages.get(characterClass.nameKey()),
                messages.get(player.style().nameKey()), player.entryLevel()));
        System.out.println(messages.get("sim.runs.ready", recommended, average(tally.readyDays, tally.ready),
                READY_BY, percent(tally.readyInTime, runs)));
        if (player.entryLevel() > recommended) {
            System.out.println(messages.get("sim.runs.goal", player.entryLevel(), average(tally.goalDays, tally.goals),
                    percent(tally.goals, runs)));
        }
        System.out.println(messages.get("sim.runs.outside", percent(tally.diedOutside, runs)));
        System.out.println(messages.get("sim.runs.first-visit", average(tally.visitDays, tally.visits),
                average(tally.visitLevels, tally.visits), percent(tally.firstWins, tally.visits),
                percent(tally.firstDeaths, tally.visits), percent(tally.firstLeaves, tally.visits)));
        System.out.println(messages.get("sim.runs.end", percent(tally.wins, runs), average(tally.winDays, tally.wins),
                tally.wins == 0 ? messages.get("sim.none") : String.format(locale, "%d%%", Math.round(tally.winHealth / tally.wins)),
                percent(tally.deaths, runs), percent(tally.timeUps, runs)));
    }

    private String percent(int count, int total) {
        return total == 0 ? messages.get("sim.none") : String.format(locale, "%d%%", Math.round(100.0 * count / total));
    }

    private String average(long sum, int count) {
        return count == 0 ? messages.get("sim.none") : String.format(locale, "%.1f", (double) sum / count);
    }

    private enum Visit {
        WON,
        DIED,
        LEFT
    }

    private static final class Tally {
        private int ready;
        private long readyDays;
        private int readyInTime;
        private int goals;
        private long goalDays;
        private int diedOutside;
        private int visits;
        private long visitDays;
        private long visitLevels;
        private int firstWins;
        private int firstDeaths;
        private int firstLeaves;
        private int wins;
        private long winDays;
        private double winHealth;
        private int deaths;
        private int timeUps;

        private void firstVisit(Run run) {
            visits++;
            visitDays += run.day();
            visitLevels += run.hero().level();
        }

        private void firstOutcome(Visit visit) {
            switch (visit) {
                case WON -> firstWins++;
                case DIED -> firstDeaths++;
                case LEFT -> firstLeaves++;
            }
        }

        private void end(Run run, Optional<Integer> readyDay, Optional<Integer> goalDay, boolean delved) {
            readyDay.ifPresent(day -> {
                ready++;
                readyDays += day;
                if (day <= READY_BY) {
                    readyInTime++;
                }
            });
            goalDay.ifPresent(day -> {
                goals++;
                goalDays += day;
            });
            Hero hero = run.hero();
            if (run.won()) {
                wins++;
                winDays += run.day();
                winHealth += 100.0 * hero.hp() / hero.maxHp();
            } else if (run.timeUp()) {
                timeUps++;
            } else {
                deaths++;
                if (!delved) {
                    diedOutside++;
                }
            }
        }
    }
}
