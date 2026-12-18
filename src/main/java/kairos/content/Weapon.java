package kairos.content;

public record Weapon(WeaponFamily family, Tier tier) implements Equipment {

    private static final TierValues PRICES = new TierValues(30, 90, 220, 0);

    public int attack() {
        return family.attack(tier);
    }

    public int spellBonus() {
        return family.spellBonus(tier);
    }

    public int critBonus() {
        return family.critBonus();
    }

    @Override
    public String nameKey() {
        return family.nameKey();
    }

    @Override
    public int price() {
        return PRICES.of(tier);
    }
}
