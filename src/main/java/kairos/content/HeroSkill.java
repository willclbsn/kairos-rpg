package kairos.content;

import kairos.combat.DamageType;
import kairos.combat.Reach;
import kairos.combat.Resource;
import kairos.combat.Skill;
import kairos.combat.SkillEffect;
import kairos.combat.SkillEffect.Ready;
import kairos.combat.SkillEffect.Shift;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static kairos.combat.DamageType.FIRE;
import static kairos.combat.DamageType.ICE;
import static kairos.combat.DamageType.LIGHTNING;
import static kairos.combat.DamageType.PHYSICAL;
import static kairos.combat.DamageType.WIND;
import static kairos.combat.Reach.ALL;
import static kairos.combat.Reach.ONE;
import static kairos.combat.Reach.SELF;
import static kairos.combat.Resource.MANA;
import static kairos.combat.Resource.TP;
import static kairos.combat.Stance.COUNTER;
import static kairos.combat.Stance.FOCUS;
import static kairos.combat.Stance.GUARD;
import static kairos.combat.Stat.ATTACK;
import static kairos.combat.Stat.DEFENSE;
import static kairos.content.CharacterClass.MAGE;
import static kairos.content.CharacterClass.WARRIOR;

public enum HeroSkill {
    WARRIOR_1(WARRIOR, 1, TP, 40, PHYSICAL, ONE, 25),
    WARRIOR_2(WARRIOR, 1, TP, 30, new Ready(GUARD)),
    WARRIOR_3(WARRIOR, 3, TP, 30, new Shift(ATTACK, 2)),
    WARRIOR_4(WARRIOR, 5, TP, 40, new Ready(COUNTER)),
    WARRIOR_5(WARRIOR, 8, TP, 60, PHYSICAL, ALL, 12),
    MAGE_1(MAGE, 1, MANA, 4, FIRE, ONE, 14),
    MAGE_2(MAGE, 1, MANA, 4, ICE, ONE, 14),
    MAGE_3(MAGE, 2, MANA, 4, LIGHTNING, ONE, 14),
    MAGE_4(MAGE, 2, MANA, 4, WIND, ONE, 14),
    MAGE_5(MAGE, 3, MANA, 6, new Ready(FOCUS)),
    MAGE_6(MAGE, 4, MANA, 10, FIRE, ALL, 10),
    MAGE_7(MAGE, 4, MANA, 10, ICE, ALL, 10),
    MAGE_8(MAGE, 5, MANA, 8, new Shift(DEFENSE, 2)),
    MAGE_9(MAGE, 7, MANA, 10, LIGHTNING, ALL, 10),
    MAGE_10(MAGE, 7, MANA, 10, WIND, ALL, 10);

    private final CharacterClass owner;
    private final int level;
    private final Skill skill;

    HeroSkill(CharacterClass owner, int level, Resource resource, int cost, SkillEffect effect) {
        this(owner, level, resource, cost, PHYSICAL, SELF, 0, effect);
    }

    HeroSkill(CharacterClass owner, int level, Resource resource, int cost, DamageType type, Reach reach, int power) {
        this(owner, level, resource, cost, type, reach, power, SkillEffect.NONE);
    }

    HeroSkill(CharacterClass owner, int level, Resource resource, int cost, DamageType type, Reach reach, int power,
              SkillEffect effect) {
        this.owner = owner;
        this.level = level;
        this.skill = new Skill("skill." + name().toLowerCase(Locale.ROOT).replace('_', '-'), resource, cost, type, reach, power, effect);
    }

    public static List<Skill> known(CharacterClass characterClass, int level) {
        return Arrays.stream(values())
                .filter(entry -> entry.owner == characterClass && entry.level <= level)
                .map(entry -> entry.skill)
                .toList();
    }
}
