package kairos.combat;

public final class Battle {

    private static final int MAX_ROUNDS = 100;

    private final Side heroes;
    private final Side enemies;
    private final Attack attack;

    public Battle(Side heroes, Side enemies, Attack attack) {
        this.heroes = heroes;
        this.enemies = enemies;
        this.attack = attack;
    }

    public BattleResult fight() {
        boolean enemiesFaster = enemies.highestAgility() > heroes.highestAgility();
        Side first = enemiesFaster ? enemies : heroes;
        Side second = enemiesFaster ? heroes : enemies;
        int rounds = 0;
        while (!heroes.defeated() && !enemies.defeated() && rounds < MAX_ROUNDS) {
            rounds++;
            phase(first, second);
            if (!second.defeated()) {
                phase(second, first);
            }
        }
        boolean heroesWon = enemies.defeated() && !heroes.defeated();
        return new BattleResult(heroesWon, rounds, heroes.healthRatio());
    }

    private void phase(Side actors, Side targets) {
        Turns turns = new Turns(actors.baseTurns());
        while (turns.remain() && !actors.defeated() && !targets.defeated()) {
            Combatant actor = actors.nextActor();
            Combatant target = targets.weakestTarget();
            turns.spend(attack.strike(actor, target, actors.packBonus()));
        }
    }
}
