package kairos.combat;

import java.util.Comparator;
import java.util.List;

public final class Side {

    private static final int PACK_BONUS_PER_MEMBER = 10;

    private final List<Combatant> members;
    private final int baseTurns;
    private final boolean pack;
    private int nextActor;

    public Side(List<Combatant> members, int baseTurns, boolean pack) {
        if (members.isEmpty() || baseTurns < 1) {
            throw new IllegalArgumentException("A side needs at least one member and one base turn");
        }
        this.members = List.copyOf(members);
        this.baseTurns = baseTurns;
        this.pack = pack;
    }

    public int baseTurns() {
        return baseTurns;
    }

    public boolean defeated() {
        return members.stream().noneMatch(Combatant::alive);
    }

    public int packBonus() {
        if (!pack) {
            return 0;
        }
        long alive = members.stream().filter(Combatant::alive).count();
        return (int) (PACK_BONUS_PER_MEMBER * (alive - 1));
    }

    public Combatant nextActor() {
        for (int offset = 0; offset < members.size(); offset++) {
            int index = (nextActor + offset) % members.size();
            Combatant candidate = members.get(index);
            if (candidate.alive()) {
                nextActor = (index + 1) % members.size();
                return candidate;
            }
        }
        throw new IllegalStateException("No member is alive");
    }

    public int highestAgility() {
        return members.stream()
                .filter(Combatant::alive)
                .mapToInt(member -> member.profile().attributes().agility())
                .max()
                .orElse(0);
    }

    public Combatant weakestTarget() {
        return members.stream()
                .filter(Combatant::alive)
                .min(Comparator.comparingInt(Combatant::hp))
                .orElseThrow();
    }

    public double healthRatio() {
        int current = members.stream().mapToInt(Combatant::hp).sum();
        int maximum = members.stream().mapToInt(member -> member.profile().maxHp()).sum();
        return (double) current / maximum;
    }
}
