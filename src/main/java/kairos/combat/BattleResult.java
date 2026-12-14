package kairos.combat;

public record BattleResult(Ending ending, int rounds) {

    public boolean won() {
        return ending == Ending.VICTORY;
    }
}
