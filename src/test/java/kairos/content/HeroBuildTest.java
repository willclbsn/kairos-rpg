package kairos.content;

import kairos.combat.Profile;
import kairos.combat.Resource;
import kairos.combat.Skill;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HeroBuildTest {

    @Test
    void healthIsTwentyPlusTenPerLevelPlusFivePerVitality() {
        assertEquals(70, build(CharacterClass.WARRIOR, 1, Tier.POOR).maxHp());
        assertEquals(50, build(CharacterClass.MAGE, 1, Tier.POOR).maxHp());
        assertEquals(95, build(CharacterClass.MAGE, 4, Tier.AVERAGE).maxHp());
    }

    @Test
    void onlyMagicClassesHaveMana() {
        assertEquals(46, build(CharacterClass.MAGE, 1, Tier.POOR).maxMana());
        assertEquals(76, build(CharacterClass.MAGE, 4, Tier.AVERAGE).maxMana());
        assertEquals(38, build(CharacterClass.WARLOCK, 1, Tier.POOR).maxMana());
        assertEquals(0, build(CharacterClass.WARRIOR, 4, Tier.AVERAGE).maxMana());
    }

    @Test
    void eachClassUsesItsOwnResource() {
        assertEquals(Resource.TP, build(CharacterClass.WARRIOR, 1, Tier.POOR).resource());
        assertEquals(Resource.MANA, build(CharacterClass.MAGE, 1, Tier.POOR).resource());
    }

    @Test
    void skillsUnlockWithLevel() {
        assertEquals(List.of("skill.warrior-1"), names(build(CharacterClass.WARRIOR, 1, Tier.POOR)));
        assertEquals(2, build(CharacterClass.WARRIOR, 8, Tier.POOR).skills().size());
        assertEquals(2, build(CharacterClass.MAGE, 1, Tier.POOR).skills().size());
        assertEquals(4, build(CharacterClass.MAGE, 2, Tier.POOR).skills().size());
        assertEquals(6, build(CharacterClass.MAGE, 4, Tier.POOR).skills().size());
        assertEquals(8, build(CharacterClass.MAGE, 7, Tier.POOR).skills().size());
    }

    @Test
    void staffBoostsSpellsButBarelyHits() {
        Profile mage = build(CharacterClass.MAGE, 4, Tier.AVERAGE);
        assertEquals(18, mage.magicAttack());
        assertEquals(3, mage.physicalAttack());
    }

    @Test
    void weaponAndArmorFollowTheirTier() {
        Profile warrior = build(CharacterClass.WARRIOR, 1, Tier.POOR);
        assertEquals(9, warrior.physicalAttack());
        assertEquals(10, warrior.defense());
        assertEquals(10, build(CharacterClass.ASSASSIN, 1, Tier.POOR).gear().critBonus());
    }

    private static Profile build(CharacterClass characterClass, int level, Tier tier) {
        return new HeroBuild(characterClass, level, tier, tier).profile();
    }

    private static List<String> names(Profile profile) {
        return profile.skills().stream().map(Skill::nameKey).toList();
    }
}
