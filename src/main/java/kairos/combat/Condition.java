package kairos.combat;

public enum Condition {
    POISON(3),
    SLEEP(2),
    PARALYSIS(3),
    SILENCE(2);

    private final int rounds;

    Condition(int rounds) {
        this.rounds = rounds;
    }

    public int rounds() {
        return rounds;
    }
}
