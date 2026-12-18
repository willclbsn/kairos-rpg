package kairos.game;

import java.util.List;
import java.util.function.ToIntFunction;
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

    public int between(int min, int max) {
        return min + below(max - min + 1);
    }

    public <T> T pick(List<T> options) {
        return options.get(below(options.size()));
    }

    public <T> T pickWeighted(List<T> options, ToIntFunction<T> weight) {
        int roll = below(options.stream().mapToInt(weight).sum());
        for (T option : options) {
            roll -= weight.applyAsInt(option);
            if (roll < 0) {
                return option;
            }
        }
        throw new IllegalStateException("Nothing to pick from");
    }
}
