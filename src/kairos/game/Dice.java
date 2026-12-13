package kairos.game;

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
}
