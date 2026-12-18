package kairos.game;

import kairos.combat.Attribute;
import kairos.combat.Attributes;
import kairos.combat.Combatant;
import kairos.content.CharacterClass;
import kairos.content.ItemType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeroTest {

    @Test
    void newHeroesStartWithTheirClassFiftyGoldAndTwoSmallPotions() {
        Hero warrior = Hero.start(CharacterClass.WARRIOR);
        Hero mage = Hero.start(CharacterClass.MAGE);
        assertEquals(new Attributes(6, 2, 8, 4, 4), warrior.attributes());
        assertEquals(1, warrior.level());
        assertEquals(70, warrior.hp());
        assertEquals(70, warrior.maxHp());
        assertEquals(0, warrior.maxMana());
        assertEquals(50, warrior.gold());
        assertEquals(2, warrior.bag().count(ItemType.SMALL_HEALTH_POTION.item()));
        assertEquals(50, mage.hp());
        assertEquals(46, mage.mana());
    }

    @Test
    void eachLevelNeedsFiftyExperienceTimesTheCurrentLevel() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        assertEquals(50, hero.experienceToNextLevel());
        assertEquals(0, hero.gainExperience(49));
        assertEquals(1, hero.gainExperience(1));
        assertEquals(2, hero.level());
        assertEquals(0, hero.experience());
        assertEquals(100, hero.experienceToNextLevel());
        assertEquals(3, hero.points());
    }

    @Test
    void oneBigGainCanRaiseSeveralLevels() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        assertEquals(2, hero.gainExperience(160));
        assertEquals(3, hero.level());
        assertEquals(10, hero.experience());
        assertEquals(6, hero.points());
    }

    @Test
    void levelsAndVitalityRaiseTheCurrentHealthWithTheMaximum() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        hero.lose(50);
        hero.gainExperience(50);
        assertEquals(80, hero.maxHp());
        assertEquals(45, hero.hp());
        hero.raise(Attribute.VITALITY);
        assertEquals(85, hero.maxHp());
        assertEquals(50, hero.hp());
    }

    @Test
    void pointsRaiseOneAttributeEach() {
        Hero hero = Hero.start(CharacterClass.MAGE);
        hero.gainExperience(50);
        hero.raise(Attribute.LUCK);
        hero.raise(Attribute.LUCK);
        hero.raise(Attribute.MAGIC);
        assertEquals(new Attributes(2, 10, 4, 5, 6), hero.attributes());
        assertEquals(0, hero.points());
        assertThrows(IllegalStateException.class, () -> hero.raise(Attribute.LUCK));
    }

    @Test
    void theClassGrowthSpendsThreePointsForEachLevel() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        hero.gainExperience(150);
        assertTrue(hero.canApplyGrowth());
        hero.applyGrowth();
        assertEquals(new Attributes(8, 2, 12, 4, 4), hero.attributes());
        assertEquals(0, hero.points());
    }

    @Test
    void theClassGrowthNeedsWholeLevelsOfPoints() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        hero.gainExperience(50);
        hero.raise(Attribute.AGILITY);
        assertFalse(hero.canApplyGrowth());
        assertThrows(IllegalStateException.class, hero::applyGrowth);
    }

    @Test
    void recoveryIsAShareOfTheMaximumThatNeverOverflows() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        assertEquals(new Hero.Recovery(0, 0), hero.recover(30));
        hero.lose(50);
        assertEquals(new Hero.Recovery(21, 0), hero.recover(30));
        assertEquals(new Hero.Recovery(14, 0), hero.recover(100));
        assertEquals(70, hero.hp());
    }

    @Test
    void lossesNeverTakeTheLastPointOfHealth() {
        Hero hero = Hero.start(CharacterClass.MAGE);
        assertEquals(49, hero.lose(100));
        assertEquals(1, hero.hp());
        assertEquals(0, hero.lose(10));
    }

    @Test
    void goldIsSpentOnlyWhenThereIsEnough() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        hero.earn(5);
        hero.pay(55);
        assertEquals(0, hero.gold());
        assertFalse(hero.canPay(1));
        assertThrows(IllegalStateException.class, () -> hero.pay(1));
    }

    @Test
    void battlesStartAndEndWithTheHerosOwnHealthAndMana() {
        Hero hero = Hero.start(CharacterClass.MAGE);
        hero.lose(50);
        Combatant fighter = hero.fighter();
        assertEquals(25, fighter.hp());
        assertEquals(46, fighter.mana());
        fighter.takeDamage(10);
        hero.afterBattle(fighter);
        assertEquals(15, hero.hp());
        fighter.takeDamage(20);
        hero.afterBattle(fighter);
        assertFalse(hero.alive());
    }
}
