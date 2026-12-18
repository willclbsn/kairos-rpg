package kairos.support;

import java.util.random.RandomGenerator;

public final class ScriptedRandom implements RandomGenerator {

    private final int[] rolls;
    private final double fraction;
    private int next;

    public ScriptedRandom(double fraction, int... rolls) {
        if (rolls.length == 0) {
            throw new IllegalArgumentException("A script needs at least one roll");
        }
        this.rolls = rolls.clone();
        this.fraction = fraction;
    }

    @Override
    public long nextLong() {
        return nextInt(Integer.MAX_VALUE);
    }

    @Override
    public int nextInt(int bound) {
        int roll = rolls[Math.min(next, rolls.length - 1)];
        next++;
        return Math.min(roll, bound - 1);
    }

    @Override
    public double nextDouble() {
        return fraction;
    }
}
