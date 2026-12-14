package kairos.combat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Bag {

    private final Map<Item, Integer> counts = new LinkedHashMap<>();

    public static Bag empty() {
        return new Bag();
    }

    public Bag add(Item item, int quantity) {
        counts.merge(item, quantity, Integer::sum);
        return this;
    }

    public int count(Item item) {
        return counts.getOrDefault(item, 0);
    }

    public int total() {
        return counts.values().stream().mapToInt(Integer::intValue).sum();
    }

    public List<Item> items() {
        return counts.keySet().stream().filter(item -> count(item) > 0).toList();
    }

    public void take(Item item) {
        int count = count(item);
        if (count == 0) {
            throw new IllegalStateException("No " + item.nameKey() + " left in the bag");
        }
        counts.put(item, count - 1);
    }
}
