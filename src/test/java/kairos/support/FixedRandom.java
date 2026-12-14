package kairos.support;

import java.util.random.RandomGenerator;

public final class FixedRandom implements RandomGenerator {

    private final int roll;
    private final double fraction;

    public FixedRandom(int roll, double fraction) {
        this.roll = roll;
        this.fraction = fraction;
    }

    @Override
    public long nextLong() {
        return roll;
    }

    @Override
    public int nextInt(int bound) {
        return Math.min(roll, bound - 1);
    }

    @Override
    public double nextDouble() {
        return fraction;
    }
}
