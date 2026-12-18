package kairos.game;

import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.content.Weapon;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Shop {

    public static final int GOOD_TIER_LEVEL = 5;
    private static final List<Tier> SOLD_TIERS = List.of(Tier.POOR, Tier.AVERAGE, Tier.GOOD);

    private final CharacterClass characterClass;
    private final Map<Ware, Integer> stock = new LinkedHashMap<>();

    public Shop(CharacterClass characterClass) {
        this.characterClass = characterClass;
        restock();
    }

    public void restock() {
        stock.clear();
        for (ItemType type : ItemType.values()) {
            stock.put(new Ware.Consumable(type), type.dailyStock());
        }
        for (Tier tier : SOLD_TIERS) {
            stock.put(new Ware.Gear(new Weapon(characterClass.weapon(), tier)), 1);
        }
        for (Tier tier : SOLD_TIERS) {
            stock.put(new Ware.Gear(new Armor(tier)), 1);
        }
    }

    public List<Ware> wares() {
        return List.copyOf(stock.keySet());
    }

    public int left(Ware ware) {
        return stock.getOrDefault(ware, 0);
    }

    public boolean locked(Ware ware, int level) {
        return ware instanceof Ware.Gear gear && gear.equipment().tier() == Tier.GOOD && level < GOOD_TIER_LEVEL;
    }

    void take(Ware ware) {
        if (left(ware) == 0) {
            throw new IllegalStateException("No " + ware + " left in the shop");
        }
        stock.merge(ware, -1, Integer::sum);
    }
}
