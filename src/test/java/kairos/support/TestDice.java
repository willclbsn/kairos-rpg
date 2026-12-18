package kairos.support;

import kairos.game.Dice;

import java.util.Random;

public final class TestDice {

    private static final double NO_SPREAD = 0.5;

    private TestDice() {
    }

    public static Dice lucky() {
        return rolling(0);
    }

    public static Dice steady() {
        return rolling(50);
    }

    public static Dice unlucky() {
        return rolling(99);
    }

    public static Dice rolling(int roll) {
        return new Dice(new FixedRandom(roll, NO_SPREAD));
    }

    public static Dice script(int... rolls) {
        return new Dice(new ScriptedRandom(NO_SPREAD, rolls));
    }

    public static Dice seeded(long seed) {
        return new Dice(new Random(seed));
    }
}
