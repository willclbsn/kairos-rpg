package kairos.game;

import java.util.List;
import java.util.random.RandomGenerator;

public final class Dice {

    private final RandomGenerator random;

    public Dice(RandomGenerator random) {
        this.random = random;
    }

    public boolean chance(int percent) {
        return random.nextInt(100) < percent;
    }

    public double spread(double range) {
        return 1 + (random.nextDouble() * 2 - 1) * range;
    }

    public int below(int bound) {
        return random.nextInt(bound);
    }

    public <T> T pick(List<T> options) {
        return options.get(below(options.size()));
    }
}
