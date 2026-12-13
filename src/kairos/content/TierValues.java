package kairos.content;

public record TierValues(int poor, int average, int good, int great) {

    public static TierValues flat(int value) {
        return new TierValues(value, value, value, value);
    }

    public int of(Tier tier) {
        return switch (tier) {
            case POOR -> poor;
            case AVERAGE -> average;
            case GOOD -> good;
            case GREAT -> great;
        };
    }
}
