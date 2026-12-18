package kairos.content;

public record Armor(Tier tier) implements Equipment {

    private static final TierValues DEFENSES = new TierValues(2, 5, 9, 14);
    private static final TierValues PRICES = new TierValues(20, 80, 200, 0);

    public int defense() {
        return DEFENSES.of(tier);
    }

    @Override
    public String nameKey() {
        return "armor";
    }

    @Override
    public int price() {
        return PRICES.of(tier);
    }
}
