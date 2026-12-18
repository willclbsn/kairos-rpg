package kairos.combat;

import java.util.List;

public final class Side {

    private static final int HERO_TURNS = 1;
    private static final int PACK_BONUS_PER_MEMBER = 10;

    private final List<Combatant> members;
    private final int baseTurns;
    private final boolean pack;
    private final boolean boss;
    private final Bag bag;
    private final Tactic tactic;
    private int nextActor;

    private Side(List<Combatant> members, int baseTurns, boolean pack, boolean boss, Bag bag, Tactic tactic) {
        if (members.isEmpty() || baseTurns < 1) {
            throw new IllegalArgumentException("A side needs at least one member and one base turn");
        }
        this.members = List.copyOf(members);
        this.baseTurns = baseTurns;
        this.pack = pack;
        this.boss = boss;
        this.bag = bag;
        this.tactic = tactic;
    }

    public static Side heroes(List<Combatant> members, Bag bag, Tactic tactic) {
        return new Side(members, HERO_TURNS, false, false, bag, tactic);
    }

    public static Side enemies(List<Combatant> members, int baseTurns, boolean pack, boolean boss, Tactic tactic) {
        return new Side(members, baseTurns, pack, boss, Bag.empty(), tactic);
    }

    public int baseTurns() {
        return baseTurns;
    }

    public boolean boss() {
        return boss;
    }

    public Bag bag() {
        return bag;
    }

    public Tactic tactic() {
        return tactic;
    }

    public List<Combatant> living() {
        return members.stream().filter(Combatant::alive).toList();
    }

    public boolean defeated() {
        return members.stream().noneMatch(Combatant::alive);
    }

    public int packBonus() {
        if (!pack) {
            return 0;
        }
        return PACK_BONUS_PER_MEMBER * (living().size() - 1);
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

    public void leaveBattle() {
        members.forEach(Combatant::leaveBattle);
    }
}
