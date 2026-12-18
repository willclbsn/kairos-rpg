package kairos.content;

import java.util.List;

public record Reward(int experience, int gold, List<Drop> drops, int theft) {

    public Reward {
        drops = List.copyOf(drops);
    }

    public Reward(int experience, int gold, Drop... drops) {
        this(experience, gold, List.of(drops), 0);
    }

    public Reward withTheft(int theft) {
        return new Reward(experience, gold, drops, theft);
    }
}
