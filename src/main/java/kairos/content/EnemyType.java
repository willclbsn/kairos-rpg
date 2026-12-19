package kairos.content;

import kairos.combat.Affinities;
import kairos.combat.Affinity;
import kairos.combat.Attributes;
import kairos.combat.Combatant;
import kairos.combat.DamageType;
import kairos.combat.Gear;
import kairos.combat.Profile;
import kairos.combat.Reach;
import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.combat.SkillEffect;
import kairos.combat.SkillEffect.Inflict;
import kairos.combat.SkillEffect.Shift;
import kairos.combat.Tactic;
import kairos.game.Dice;

import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import static kairos.combat.Affinity.RESIST;
import static kairos.combat.Affinity.WEAK;
import static kairos.combat.Condition.POISON;
import static kairos.combat.Condition.SLEEP;
import static kairos.combat.DamageType.FIRE;
import static kairos.combat.DamageType.ICE;
import static kairos.combat.DamageType.LIGHTNING;
import static kairos.combat.DamageType.PHYSICAL;
import static kairos.combat.DamageType.WIND;
import static kairos.combat.Reach.ONE;
import static kairos.combat.Reach.SELF;
import static kairos.combat.Stat.AGILITY;
import static kairos.combat.Stat.ATTACK;
import static kairos.combat.Stat.DEFENSE;
import static kairos.content.Material.HERB;
import static kairos.content.Material.LEATHER;
import static kairos.content.Material.ORE;
import static kairos.content.Material.SILK;
import static kairos.content.Rank.BOSS;
import static kairos.content.Rank.COMMON;
import static kairos.content.Rank.PACK;
import static kairos.content.Tier.AVERAGE;
import static kairos.content.WeaponFamily.DAGGER;
import static kairos.content.WeaponFamily.SPEAR;

public enum EnemyType {
    WOLF(18, new Attributes(5, 1, 3, 7, 3), 14, PACK, affinities(WEAK, FIRE),
            new Reward(12, 5, new Drop(LEATHER, 30))),
    BOAR(32, new Attributes(7, 1, 6, 3, 2), 14, COMMON, affinities(WEAK, ICE),
            new Reward(18, 8, new Drop(LEATHER, 40)),
            damageSkill("skill.boar-1", PHYSICAL, 22)),
    FUNGUS(22, new Attributes(4, 5, 4, 2, 4), 11, COMMON, affinities(WEAK, FIRE).immuneTo(POISON),
            new Reward(14, 4, new Drop(HERB, 35)),
            effectSkill("skill.fungus-1", ONE, new Inflict(POISON, 40))),
    BANDIT(30, new Attributes(7, 2, 4, 6, 6), 14, COMMON, affinities(WEAK, LIGHTNING),
            new Reward(20, 15, new Drop(new Weapon(DAGGER, AVERAGE), 5)).withTheft(15),
            effectSkill("skill.bandit-1", ONE, new Shift(AGILITY, -1))),
    GIANT_BAT(20, new Attributes(7, 2, 3, 10, 4), 10, PACK, affinities(WEAK, WIND),
            new Reward(15, 4),
            effectSkill("skill.giant-bat-1", ONE, new Shift(AGILITY, -1))),
    CAVE_SPIDER(34, new Attributes(8, 4, 5, 8, 6), 10, COMMON, affinities(WEAK, FIRE).with(RESIST, ICE),
            new Reward(26, 8, new Drop(SILK, 30)),
            effectSkill("skill.cave-spider-1", ONE, new Inflict(POISON, 35)),
            effectSkill("skill.cave-spider-2", ONE, new Shift(AGILITY, -1))),
    LIVING_ROCK(60, new Attributes(11, 1, 14, 1, 1), 18, COMMON, Affinities.none().immuneTo(POISON, SLEEP),
            new Reward(40, 12, new Drop(ORE, 60))),
    SKELETON(45, new Attributes(11, 1, 8, 4, 2), 14, COMMON, affinities(WEAK, FIRE).with(RESIST, ICE).immuneTo(POISON, SLEEP),
            new Reward(22, 6, new Drop(ORE, 25))),
    GOBLIN(30, new Attributes(8, 2, 5, 6, 5), 12, PACK, affinities(WEAK, ICE),
            new Reward(14, 7, new Drop(new Weapon(SPEAR, AVERAGE), 5))),
    SPECTER(38, new Attributes(2, 11, 4, 7, 5), 6, COMMON, affinities(WEAK, FIRE, LIGHTNING).with(RESIST, PHYSICAL),
            new Reward(24, 5),
            damageSkill("skill.specter-1", ICE, 16),
            effectSkill("skill.specter-2", ONE, new Inflict(SLEEP, 30))),
    BOSS_1(160, new Attributes(13, 6, 4, 5, 5), 24, BOSS, affinities(WEAK, LIGHTNING).immuneTo(SLEEP),
            new Reward(150, 80),
            effectSkill("skill.boss-1-1", ONE, new Shift(ATTACK, -1)),
            effectSkill("skill.boss-1-2", SELF, new Shift(DEFENSE, 1)));

    private static final int MIN_PACK = 2;
    private static final int MAX_PACK = 3;

    private final int maxHp;
    private final Attributes attributes;
    private final int attackPower;
    private final Rank rank;
    private final Affinities affinities;
    private final Reward reward;
    private final List<Skill> skills;

    EnemyType(int maxHp, Attributes attributes, int attackPower, Rank rank, Affinities affinities, Reward reward, Skill... skills) {
        this.maxHp = maxHp;
        this.attributes = attributes;
        this.attackPower = attackPower;
        this.rank = rank;
        this.affinities = affinities;
        this.reward = reward;
        this.skills = List.of(skills);
    }

    private static Affinities affinities(Affinity affinity, DamageType... types) {
        return Affinities.none().with(affinity, types);
    }

    private static Skill damageSkill(String nameKey, DamageType type, int power) {
        return new Skill(nameKey, Resource.NONE, 0, type, ONE, power);
    }

    private static Skill effectSkill(String nameKey, Reach reach, SkillEffect effect) {
        return new Skill(nameKey, Resource.NONE, 0, PHYSICAL, reach, 0, effect);
    }

    public String nameKey() {
        return "enemy." + name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public Rank rank() {
        return rank;
    }

    public Reward reward() {
        return reward;
    }

    public Profile profile() {
        return new Profile(nameKey(), attributes, maxHp, 0, Resource.NONE, Gear.NONE, attackPower, affinities, skills);
    }

    public int rollGroupSize(Dice dice) {
        if (rank != PACK) {
            return 1;
        }
        return MIN_PACK + dice.below(MAX_PACK - MIN_PACK + 1);
    }

    public Side group(int size, Tactic tactic) {
        Profile profile = profile();
        List<Combatant> members = IntStream.range(0, size).mapToObj(index -> new Combatant(profile)).toList();
        return Side.enemies(members, rank.baseTurns(), rank == PACK, rank == BOSS, tactic);
    }
}
