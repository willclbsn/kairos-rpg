package kairos.game;

import kairos.combat.Attribute;
import kairos.combat.Attributes;
import kairos.combat.Combatant;
import kairos.combat.DamageType;
import kairos.combat.Item;
import kairos.combat.Reach;
import kairos.combat.Resource;
import kairos.combat.Skill;
import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.content.WeaponFamily;

import java.util.List;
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

    @Test
    void heroesStartWithThePoorWeaponOfTheirClassAndPoorArmor() {
        Hero warrior = Hero.start(CharacterClass.WARRIOR);
        assertEquals(new Weapon(WeaponFamily.SWORD, Tier.POOR), warrior.weapon());
        assertEquals(new Armor(Tier.POOR), warrior.armor());
        assertEquals(new Weapon(WeaponFamily.STAFF, Tier.POOR), Hero.start(CharacterClass.MAGE).weapon());
        assertEquals(List.of(), warrior.stash());
    }

    @Test
    void equippingSwapsWithWhatIsStored() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        Weapon better = new Weapon(WeaponFamily.SWORD, Tier.AVERAGE);
        hero.store(better);
        hero.store(new Armor(Tier.AVERAGE));
        hero.equip(better);
        hero.equip(new Armor(Tier.AVERAGE));
        assertEquals(better, hero.weapon());
        assertEquals(12, hero.profile().physicalAttack());
        assertEquals(13, hero.profile().defense());
        assertEquals(List.of(new Weapon(WeaponFamily.SWORD, Tier.POOR), new Armor(Tier.POOR)), hero.stash());
    }

    @Test
    void onlyTheWeaponOfTheClassCanBeEquipped() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        Weapon dagger = new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE);
        hero.store(dagger);
        assertFalse(hero.canEquip(dagger));
        assertThrows(IllegalStateException.class, () -> hero.equip(dagger));
        assertTrue(hero.canEquip(new Armor(Tier.GOOD)));
        assertThrows(IllegalStateException.class, () -> hero.equip(new Armor(Tier.GOOD)));
    }

    @Test
    void storedGearCanBeDiscarded() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        Weapon dagger = new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE);
        hero.store(dagger);
        hero.discard(dagger);
        assertEquals(List.of(), hero.stash());
        assertThrows(IllegalStateException.class, () -> hero.discard(dagger));
    }

    @Test
    void onlyPotionsWorkOutsideBattlesAndOnlyWhenTheyHelp() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        Item potion = ItemType.SMALL_HEALTH_POTION.item();
        assertFalse(hero.canUse(potion));
        hero.lose(50);
        assertEquals(new Hero.Recovery(30, 0), hero.use(potion));
        assertEquals(1, hero.bag().count(potion));
        hero.bag().add(ItemType.ANTIDOTE.item(), 1);
        assertTrue(hero.battleOnly(ItemType.ANTIDOTE.item()));
        assertFalse(hero.canUse(ItemType.ANTIDOTE.item()));
        assertFalse(hero.battleOnly(potion));
        assertFalse(hero.canUse(ItemType.LARGE_HEALTH_POTION.item()));
    }

    @Test
    void notesAreKeptInTheOrderTheyAreTakenAndNeverTwice() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        assertEquals(List.of(), hero.notes());
        hero.takeNote("note.boss-1.flash");
        hero.takeNote("note.boss-1.thunder");
        assertEquals(List.of("note.boss-1.flash", "note.boss-1.thunder"), hero.notes());
        assertTrue(hero.knows("note.boss-1.thunder"));
        assertFalse(hero.knows("note.boss-1.twice"));
        assertThrows(IllegalStateException.class, () -> hero.takeNote("note.boss-1.flash"));
    }

    @Test
    void manaPotionsRestoreOnlyWhatIsMissing() {
        Hero hero = Hero.start(CharacterClass.MAGE);
        Item potion = ItemType.SMALL_MANA_POTION.item();
        hero.bag().add(potion, 1);
        assertFalse(hero.canUse(potion));
        Combatant fighter = hero.fighter();
        fighter.pay(new Skill("skill.mage-1", Resource.MANA, 4, DamageType.FIRE, Reach.ONE, 14));
        hero.afterBattle(fighter);
        assertEquals(new Hero.Recovery(0, 4), hero.use(potion));
        assertEquals(46, hero.mana());
    }
}
