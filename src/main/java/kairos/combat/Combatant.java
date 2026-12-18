package kairos.combat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class Combatant {

    private static final int MAX_TP = 100;
    private static final int MAX_LEVEL = 2;
    private static final int LEVEL_ROUNDS = 3;
    private static final int POISON_SHARE = 10;

    private final Profile profile;
    private final Map<Stat, Integer> levels = new EnumMap<>(Stat.class);
    private final Map<Stat, Integer> levelRounds = new EnumMap<>(Stat.class);
    private final Set<Stance> stances = EnumSet.noneOf(Stance.class);
    private int hp;
    private int mana;
    private int tp;
    private Condition condition;
    private int conditionRounds;

    public Combatant(Profile profile) {
        this(profile, profile.maxHp(), profile.maxMana());
    }

    public Combatant(Profile profile, int hp, int mana) {
        this.profile = profile;
        this.hp = Math.clamp(hp, 0, profile.maxHp());
        this.mana = Math.clamp(mana, 0, profile.maxMana());
    }

    public Profile profile() {
        return profile;
    }

    public int hp() {
        return hp;
    }

    public int mana() {
        return mana;
    }

    public int tp() {
        return tp;
    }

    public boolean alive() {
        return hp > 0;
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    public void heal(int amount) {
        hp = Math.min(profile.maxHp(), hp + amount);
    }

    public void restoreMana(int amount) {
        mana = Math.min(profile.maxMana(), mana + amount);
    }

    public void gainTp(int amount) {
        if (profile.resource() == Resource.TP) {
            tp = Math.min(MAX_TP, tp + amount);
        }
    }

    public void resetTp() {
        tp = 0;
    }

    public boolean canAfford(Skill skill) {
        return switch (skill.resource()) {
            case NONE -> true;
            case MANA -> mana >= skill.cost();
            case TP -> tp >= skill.cost();
        };
    }

    public void pay(Skill skill) {
        if (!canAfford(skill)) {
            throw new IllegalStateException("Not enough " + skill.resource() + " for " + skill.nameKey());
        }
        switch (skill.resource()) {
            case MANA -> mana -= skill.cost();
            case TP -> tp -= skill.cost();
            case NONE -> {
            }
        }
    }

    public int level(Stat stat) {
        return levels.getOrDefault(stat, 0);
    }

    public int levelRounds(Stat stat) {
        return levelRounds.getOrDefault(stat, 0);
    }

    public boolean canShift(Stat stat, int delta) {
        return Math.clamp(level(stat) + delta, -MAX_LEVEL, MAX_LEVEL) != level(stat);
    }

    public int shift(Stat stat, int delta) {
        int level = Math.clamp(level(stat) + delta, -MAX_LEVEL, MAX_LEVEL);
        if (level == 0) {
            levels.remove(stat);
            levelRounds.remove(stat);
        } else {
            levels.put(stat, level);
            levelRounds.put(stat, LEVEL_ROUNDS);
        }
        return level;
    }

    public List<Stat> tickLevels() {
        List<Stat> expired = new ArrayList<>();
        for (Stat stat : Stat.values()) {
            int rounds = levelRounds(stat);
            if (rounds == 1) {
                levels.remove(stat);
                levelRounds.remove(stat);
                expired.add(stat);
            } else if (rounds > 1) {
                levelRounds.put(stat, rounds - 1);
            }
        }
        return expired;
    }

    public Optional<Condition> condition() {
        return Optional.ofNullable(condition);
    }

    public int conditionRounds() {
        return conditionRounds;
    }

    public boolean has(Condition condition) {
        return this.condition == condition;
    }

    public boolean immuneTo(Condition condition) {
        return profile.affinities().immune(condition);
    }

    public void afflict(Condition condition) {
        this.condition = condition;
        this.conditionRounds = condition.rounds();
    }

    public void cure() {
        condition = null;
        conditionRounds = 0;
    }

    public Optional<Condition> tickCondition() {
        if (condition == null) {
            return Optional.empty();
        }
        conditionRounds--;
        if (conditionRounds > 0) {
            return Optional.empty();
        }
        Condition expired = condition;
        cure();
        return Optional.of(expired);
    }

    public int poisonDamage() {
        return Math.max(1, profile.maxHp() / POISON_SHARE);
    }

    public boolean holds(Stance stance) {
        return stances.contains(stance);
    }

    public void assume(Stance stance) {
        stances.add(stance);
    }

    public boolean release(Stance stance) {
        return stances.remove(stance);
    }

    public void startTurn() {
        stances.remove(Stance.GUARD);
        stances.remove(Stance.COUNTER);
    }

    public void leaveBattle() {
        resetTp();
        levels.clear();
        levelRounds.clear();
        stances.clear();
        cure();
    }
}
