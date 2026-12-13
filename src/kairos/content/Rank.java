package kairos.content;

public enum Rank {
    COMMON(1),
    PACK(1),
    BOSS(2);

    private final int baseTurns;

    Rank(int baseTurns) {
        this.baseTurns = baseTurns;
    }

    public int baseTurns() {
        return baseTurns;
    }
}
