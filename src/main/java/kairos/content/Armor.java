package kairos.content;

public final class Armor {

    private static final TierValues DEFENSE = new TierValues(2, 5, 9, 14);

    private Armor() {
    }

    public static int defense(Tier tier) {
        return DEFENSE.of(tier);
    }
}
