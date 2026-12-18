package kairos.combat;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Affinities {

    private final Map<DamageType, Affinity> byType;
    private final Set<Condition> immunities;

    private Affinities(Map<DamageType, Affinity> byType, Set<Condition> immunities) {
        this.byType = byType;
        this.immunities = immunities;
    }

    public static Affinities none() {
        return new Affinities(new EnumMap<>(DamageType.class), EnumSet.noneOf(Condition.class));
    }

    public Affinities with(Affinity affinity, DamageType... types) {
        Map<DamageType, Affinity> copy = new EnumMap<>(DamageType.class);
        copy.putAll(byType);
        for (DamageType type : types) {
            copy.put(type, affinity);
        }
        return new Affinities(copy, immunities);
    }

    public Affinities immuneTo(Condition... conditions) {
        Set<Condition> copy = EnumSet.noneOf(Condition.class);
        copy.addAll(immunities);
        copy.addAll(List.of(conditions));
        return new Affinities(byType, copy);
    }

    public Affinity against(DamageType type) {
        return byType.getOrDefault(type, Affinity.NEUTRAL);
    }

    public boolean immune(Condition condition) {
        return immunities.contains(condition);
    }
}
