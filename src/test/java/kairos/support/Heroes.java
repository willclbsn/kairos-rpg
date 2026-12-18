package kairos.support;

import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.game.Hero;

public final class Heroes {

    private static final int CHAMPION_LEVEL = 8;

    private Heroes() {
    }

    public static Hero champion() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        while (hero.level() < CHAMPION_LEVEL) {
            hero.gainExperience(hero.experienceToNextLevel() - hero.experience());
        }
        hero.applyGrowth();
        Weapon sword = new Weapon(CharacterClass.WARRIOR.weapon(), Tier.GREAT);
        Armor armor = new Armor(Tier.GREAT);
        hero.store(sword);
        hero.store(armor);
        hero.equip(sword);
        hero.equip(armor);
        return hero;
    }
}
