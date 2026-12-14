package kairos.combat;

import java.util.EnumMap;
import java.util.Map;

public final class Affinities {

    private final Map<DamageType, Affinity> byType;

    private Affinities(Map<DamageType, Affinity> byType) {
        this.byType = byType;
    }

    public static Affinities none() {
        return new Affinities(new EnumMap<>(DamageType.class));
    }

    public Affinities with(Affinity affinity, DamageType... types) {
        Map<DamageType, Affinity> copy = new EnumMap<>(DamageType.class);
        copy.putAll(byType);
        for (DamageType type : types) {
            copy.put(type, affinity);
        }
        return new Affinities(copy);
    }

    public Affinity against(DamageType type) {
        return byType.getOrDefault(type, Affinity.NEUTRAL);
    }
}
