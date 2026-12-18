package kairos.game;

@FunctionalInterface
public interface GameLog {

    void record(GameEvent event);

    static GameLog silent() {
        return event -> {
        };
    }
}
