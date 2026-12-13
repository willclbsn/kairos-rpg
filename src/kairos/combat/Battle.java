package kairos.combat;

public final class Battle {

    private static final int MAX_ROUNDS = 100;

    private final Side heroes;
    private final Side enemies;
    private final Resolver resolver;
    private boolean escaped;

    public Battle(Side heroes, Side enemies, Resolver resolver) {
        this.heroes = heroes;
        this.enemies = enemies;
        this.resolver = resolver;
    }

    public BattleResult fight() {
        boolean enemiesFaster = enemies.highestAgility() > heroes.highestAgility();
        Side first = enemiesFaster ? enemies : heroes;
        Side second = enemiesFaster ? heroes : enemies;
        int rounds = 0;
        while (ongoing() && rounds < MAX_ROUNDS) {
            rounds++;
            phase(first, second);
            if (ongoing()) {
                phase(second, first);
            }
        }
        heroes.resetTp();
        enemies.resetTp();
        return new BattleResult(ending(), rounds);
    }

    private boolean ongoing() {
        return !escaped && !heroes.defeated() && !enemies.defeated();
    }

    private void phase(Side actors, Side targets) {
        Turns turns = new Turns(actors.baseTurns());
        while (turns.remain() && ongoing()) {
            Combatant actor = actors.nextActor();
            Action action = actors.tactic().choose(actor, actors, targets);
            Outcome outcome = resolver.resolve(action, actor, actors, targets);
            if (outcome == Outcome.ESCAPED) {
                escaped = true;
            }
            turns.spend(outcome);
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
