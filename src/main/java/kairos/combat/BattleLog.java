package kairos.combat;

@FunctionalInterface
public interface BattleLog {

    void record(BattleEvent event);

    static BattleLog silent() {
        return event -> {
        };
    }
}
