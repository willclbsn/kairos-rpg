package kairos.content;

import kairos.combat.DamageType;
import kairos.combat.Reach;
import kairos.combat.Resource;
import kairos.combat.Skill;

import java.util.Arrays;
import java.util.List;

import static kairos.combat.DamageType.FIRE;
import static kairos.combat.DamageType.ICE;
import static kairos.combat.DamageType.LIGHTNING;
import static kairos.combat.DamageType.PHYSICAL;
import static kairos.combat.DamageType.WIND;
import static kairos.combat.Reach.ALL;
import static kairos.combat.Reach.ONE;
import static kairos.combat.Resource.MANA;
import static kairos.combat.Resource.TP;
import static kairos.content.CharacterClass.MAGE;
import static kairos.content.CharacterClass.WARRIOR;

public enum HeroSkill {
    WARRIOR_1(WARRIOR, 1, TP, 40, PHYSICAL, ONE, 25),
    WARRIOR_5(WARRIOR, 8, TP, 60, PHYSICAL, ALL, 12),
    MAGE_1(MAGE, 1, MANA, 4, FIRE, ONE, 14),
    MAGE_2(MAGE, 1, MANA, 4, ICE, ONE, 14),
    MAGE_3(MAGE, 2, MANA, 4, LIGHTNING, ONE, 14),
    MAGE_4(MAGE, 2, MANA, 4, WIND, ONE, 14),
    MAGE_6(MAGE, 4, MANA, 10, FIRE, ALL, 10),
    MAGE_7(MAGE, 4, MANA, 10, ICE, ALL, 10),
    MAGE_9(MAGE, 7, MANA, 10, LIGHTNING, ALL, 10),
    MAGE_10(MAGE, 7, MANA, 10, WIND, ALL, 10);

    private final CharacterClass owner;
    private final int level;
    private final Skill skill;

    HeroSkill(CharacterClass owner, int level, Resource resource, int cost, DamageType type, Reach reach, int power) {
        this.owner = owner;
        this.level = level;
        this.skill = new Skill("skill." + name().toLowerCase().replace('_', '-'), resource, cost, type, reach, power);
    }

    public static List<Skill> known(CharacterClass characterClass, int level) {
        return Arrays.stream(values())
                .filter(entry -> entry.owner == characterClass && entry.level <= level)
                .map(entry -> entry.skill)
                .toList();
    }
}
