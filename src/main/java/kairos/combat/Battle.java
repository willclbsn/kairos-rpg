package kairos.combat;

import java.util.List;

public final class Battle {

    private static final int MAX_ROUNDS = 100;

    private final Side heroes;
    private final Side enemies;
    private final Resolver resolver;
    private final BattleLog log;
    private boolean escaped;

    public Battle(Side heroes, Side enemies, Resolver resolver) {
        this(heroes, enemies, resolver, BattleLog.silent());
    }

    public Battle(Side heroes, Side enemies, Resolver resolver, BattleLog log) {
        this.heroes = heroes;
        this.enemies = enemies;
        this.resolver = resolver;
        this.log = log;
    }

    public BattleResult fight() {
        log.record(new BattleEvent.Started(heroes, enemies));
        boolean enemiesFaster = enemies.highestAgility() > heroes.highestAgility();
        Side first = enemiesFaster ? enemies : heroes;
        Side second = enemiesFaster ? heroes : enemies;
        int rounds = 0;
        while (ongoing() && rounds < MAX_ROUNDS) {
            rounds++;
            log.record(new BattleEvent.RoundStarted(rounds));
            phase(first, second);
            if (ongoing()) {
                phase(second, first);
            }
            if (ongoing()) {
                endRound();
            }
        }
        heroes.leaveBattle();
        enemies.leaveBattle();
        return new BattleResult(ending(), rounds);
    }

    private boolean ongoing() {
        return !escaped && !heroes.defeated() && !enemies.defeated();
    }

    private void phase(Side actors, Side targets) {
        log.record(new BattleEvent.PhaseStarted(actors));
        actors.living().forEach(Combatant::startTurn);
        Turns turns = new Turns(actors.baseTurns());
        while (turns.remain() && ongoing()) {
            Combatant actor = actors.nextActor();
            log.record(new BattleEvent.TurnsLeft(actors, turns.full(), turns.blinking()));
            if (resolver.losesAction(actor, log)) {
                turns.spend(Outcome.NORMAL);
                continue;
            }
            Action action = actors.tactic().choose(actor, actors, targets);
            log.record(new BattleEvent.Acted(actor, action));
            Outcome outcome = resolver.resolve(action, actor, actors, targets, log);
            if (outcome == Outcome.ESCAPED) {
                escaped = true;
            }
            turns.spend(outcome);
        }
    }

    private void endRound() {
        List<Side> sides = List.of(heroes, enemies);
        for (Side side : sides) {
            for (Combatant member : side.living()) {
                if (member.has(Condition.POISON)) {
                    int amount = member.poisonDamage();
                    member.takeDamage(amount);
                    log.record(new BattleEvent.PoisonDamage(member, amount));
                    if (!member.alive()) {
                        log.record(new BattleEvent.Fell(member));
                    }
                }
            }
        }
        for (Side side : sides) {
            for (Combatant member : side.living()) {
                member.tickCondition().ifPresent(condition -> log.record(new BattleEvent.Recovered(member, condition)));
                member.tickLevels().forEach(stat -> log.record(new BattleEvent.LevelExpired(member, stat)));
            }
        }
    }

    private Ending ending() {
        if (escaped) {
            return Ending.ESCAPE;
        }
        if (heroes.defeated()) {
            return Ending.DEFEAT;
        }
        return enemies.defeated() ? Ending.VICTORY : Ending.UNFINISHED;
    }
}
