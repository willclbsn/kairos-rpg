package kairos.game;

import kairos.combat.Attribute;
import kairos.combat.Attributes;
import kairos.combat.Bag;
import kairos.combat.Combatant;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.Profile;
import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.Equipment;
import kairos.content.HeroBuild;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.content.Weapon;

import java.util.ArrayList;
import java.util.List;

public final class Hero {

    public static final int BASE_EXPERIENCE = 30;
    public static final int EXPERIENCE_PER_LEVEL = 20;
    public static final int POINTS_PER_LEVEL = 3;
    private static final int STARTING_GOLD = 50;
    private static final int STARTING_POTIONS = 2;

    private final CharacterClass characterClass;
    private final Bag bag;
    private final List<Equipment> stash = new ArrayList<>();
    private final List<String> notes = new ArrayList<>();
    private Weapon weapon;
    private Armor armor;
    private Attributes attributes;
    private int level = 1;
    private int experience;
    private int points;
    private int hp;
    private int mana;
    private int gold;

    private Hero(CharacterClass characterClass, int gold, Bag bag) {
        this.characterClass = characterClass;
        this.gold = gold;
        this.bag = bag;
        this.weapon = new Weapon(characterClass.weapon(), Tier.POOR);
        this.armor = new Armor(Tier.POOR);
        this.attributes = characterClass.attributesAt(level);
        this.hp = maxHp();
        this.mana = maxMana();
    }

    public static Hero start(CharacterClass characterClass) {
        return new Hero(characterClass, STARTING_GOLD, Bag.empty().add(ItemType.SMALL_HEALTH_POTION.item(), STARTING_POTIONS));
    }

    public Profile profile() {
        return new HeroBuild(characterClass, level, attributes, weapon.tier(), armor.tier()).profile();
    }

    public Combatant fighter() {
        return new Combatant(profile(), hp, mana);
    }

    public void afterBattle(Combatant fighter) {
        hp = fighter.hp();
        mana = fighter.mana();
    }

    public boolean alive() {
        return hp > 0;
    }

    public int maxHp() {
        return profile().maxHp();
    }

    public int maxMana() {
        return profile().maxMana();
    }

    public int experienceToNextLevel() {
        return BASE_EXPERIENCE + EXPERIENCE_PER_LEVEL * level;
    }

    public int gainExperience(int amount) {
        int before = level;
        experience += amount;
        while (experience >= experienceToNextLevel()) {
            int needed = experienceToNextLevel();
            grow(() -> {
                experience -= needed;
                level++;
                points += POINTS_PER_LEVEL;
            });
        }
        return level - before;
    }

    public void raise(Attribute attribute) {
        if (points == 0) {
            throw new IllegalStateException("No attribute points left");
        }
        grow(() -> {
            attributes = attributes.plus(attribute, 1);
            points--;
        });
    }

    public boolean canApplyGrowth() {
        return points > 0 && points % POINTS_PER_LEVEL == 0;
    }

    public void applyGrowth() {
        if (!canApplyGrowth()) {
            throw new IllegalStateException("The class growth needs whole levels of points");
        }
        grow(() -> {
            attributes = attributes.plus(characterClass.growth().times(points / POINTS_PER_LEVEL));
            points = 0;
        });
    }

    public boolean canEquip(Equipment equipment) {
        return switch (equipment) {
            case Weapon candidate -> candidate.family() == characterClass.weapon();
            case Armor candidate -> true;
        };
    }

    public void equip(Equipment equipment) {
        if (!stash.contains(equipment) || !canEquip(equipment)) {
            throw new IllegalStateException("Cannot equip " + equipment);
        }
        stash.remove(equipment);
        switch (equipment) {
            case Weapon chosen -> {
                stash.add(weapon);
                weapon = chosen;
            }
            case Armor chosen -> {
                stash.add(armor);
                armor = chosen;
            }
        }
    }

    public void store(Equipment equipment) {
        stash.add(equipment);
    }

    public void discard(Equipment equipment) {
        if (!stash.remove(equipment)) {
            throw new IllegalStateException("No " + equipment + " in the stash");
        }
    }

    public boolean battleOnly(Item item) {
        return switch (item.effect()) {
            case ItemEffect.Heal heal -> false;
            case ItemEffect.RestoreMana restore -> false;
            case ItemEffect.Cure cure -> true;
            case ItemEffect.Boost boost -> true;
            case ItemEffect.Blast blast -> true;
        };
    }

    public boolean canUse(Item item) {
        if (bag.count(item) == 0) {
            return false;
        }
        return switch (item.effect()) {
            case ItemEffect.Heal heal -> hp < maxHp();
            case ItemEffect.RestoreMana restore -> mana < maxMana();
            case ItemEffect.Cure cure -> false;
            case ItemEffect.Boost boost -> false;
            case ItemEffect.Blast blast -> false;
        };
    }

    public Recovery use(Item item) {
        if (!canUse(item)) {
            throw new IllegalStateException("Cannot use " + item.nameKey() + " now");
        }
        bag.take(item);
        if (item.effect() instanceof ItemEffect.Heal heal) {
            int healed = Math.min(heal.amount(), maxHp() - hp);
            hp += healed;
            return new Recovery(healed, 0);
        }
        int restored = Math.min(((ItemEffect.RestoreMana) item.effect()).amount(), maxMana() - mana);
        mana += restored;
        return new Recovery(0, restored);
    }

    public Recovery recover(int percent) {
        int healed = Math.min(maxHp() - hp, maxHp() * percent / 100);
        int restored = Math.min(maxMana() - mana, maxMana() * percent / 100);
        hp += healed;
        mana += restored;
        return new Recovery(healed, restored);
    }

    public int lose(int percent) {
        int lost = Math.min(hp - 1, maxHp() * percent / 100);
        hp -= lost;
        return lost;
    }

    public void earn(int amount) {
        gold += amount;
    }

    public boolean canPay(int amount) {
        return gold >= amount;
    }

    public void pay(int amount) {
        if (!canPay(amount)) {
            throw new IllegalStateException("Not enough gold");
        }
        gold -= amount;
    }

    public CharacterClass characterClass() {
        return characterClass;
    }

    public Bag bag() {
        return bag;
    }

    public Weapon weapon() {
        return weapon;
    }

    public Armor armor() {
        return armor;
    }

    public List<Equipment> stash() {
        return List.copyOf(stash);
    }

    public void takeNote(String note) {
        if (knows(note)) {
            throw new IllegalStateException("The note " + note + " is already taken");
        }
        notes.add(note);
    }

    public boolean knows(String note) {
        return notes.contains(note);
    }

    public List<String> notes() {
        return List.copyOf(notes);
    }

    public Attributes attributes() {
        return attributes;
    }

    public int level() {
        return level;
    }

    public int experience() {
        return experience;
    }

    public int points() {
        return points;
    }

    public int hp() {
        return hp;
    }

    public int mana() {
        return mana;
    }

    public int gold() {
        return gold;
    }

    private void grow(Runnable change) {
        int oldMaxHp = maxHp();
        int oldMaxMana = maxMana();
        change.run();
        hp += maxHp() - oldMaxHp;
        mana += maxMana() - oldMaxMana;
    }

    public record Recovery(int hp, int mana) {
    }
}
