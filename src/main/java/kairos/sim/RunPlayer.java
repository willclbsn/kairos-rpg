package kairos.sim;

import kairos.combat.Affinities;
import kairos.combat.Affinity;
import kairos.combat.Attribute;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.Tactic;
import kairos.content.Armor;
import kairos.content.Equipment;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.game.Activity;
import kairos.game.Expedition;
import kairos.game.GameLog;
import kairos.game.Hero;
import kairos.game.Lodging;
import kairos.game.Run;
import kairos.game.Ware;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

final class RunPlayer {

    private static final double REST_BELOW = 0.5;
    private static final double DRINK_BELOW = 0.6;
    private static final double LEAVE_BELOW = 0.4;
    private static final double MANA_BELOW = 0.3;
    private static final int HEALTH_POTIONS = 4;
    private static final int MANA_POTIONS = 2;
    private static final int STONES = 2;
    private static final List<Tier> UPGRADES = List.of(Tier.AVERAGE, Tier.GOOD);
    private static final List<ItemType> HEALTH = List.of(ItemType.SMALL_HEALTH_POTION, ItemType.MEDIUM_HEALTH_POTION);

    private final PlayStyle style;
    private final int entryLevel;
    private final Tactic tactic;

    RunPlayer(PlayStyle style, int entryLevel) {
        this.style = style;
        this.entryLevel = entryLevel;
        this.tactic = style.tactic();
    }

    PlayStyle style() {
        return style;
    }

    int entryLevel() {
        return entryLevel;
    }

    Tactic tactic() {
        return tactic;
    }

    boolean wantsDungeon(Run run) {
        Hero hero = run.hero();
        boolean ready = hero.level() >= entryLevel && (!style.careful() || hero.hp() == hero.maxHp());
        return run.canEnterDungeon() && (run.onLastDay() || ready);
    }

    void prepare(Run run) {
        spendPoints(run.hero());
        for (Tier tier : UPGRADES) {
            upgrade(run, new Weapon(run.hero().characterClass().weapon(), tier));
            upgrade(run, new Armor(tier));
        }
    }

    void stockUp(Run run) {
        if (!style.careful()) {
            return;
        }
        if (run.hero().maxMana() > 0) {
            stock(run, ItemType.SMALL_MANA_POTION, MANA_POTIONS);
        } else {
            stoneAgainst(run.finalDungeon().boss().profile().affinities()).ifPresent(stone -> stock(run, stone, STONES));
        }
        stock(run, ItemType.SMALL_HEALTH_POTION, HEALTH_POTIONS);
    }

    Optional<Activity> next(Run run) {
        Hero hero = run.hero();
        boolean odd = run.day() % 2 == 1;
        List<Activity> plan = List.of(
                odd ? Activity.EXPLORE_FOREST : Activity.GUILD_MISSION,
                odd ? Activity.PRACTICE : Activity.HELP_VILLAGERS);
        if (style.careful() && hero.hp() < hero.maxHp() * REST_BELOW && run.canPerform(Activity.REST)) {
            return Optional.of(Activity.REST);
        }
        return plan.stream().filter(run::canPerform).findFirst();
    }

    boolean pressOn(Run run, Expedition expedition) {
        Hero hero = run.hero();
        spendPoints(hero);
        if (!style.careful()) {
            return true;
        }
        for (ItemType potion : HEALTH) {
            drink(run, potion, () -> hero.hp() < hero.maxHp() * DRINK_BELOW);
        }
        drink(run, ItemType.SMALL_MANA_POTION, () -> hero.mana() < hero.maxMana() * MANA_BELOW);
        return !expedition.canLeave() || hero.hp() >= hero.maxHp() * LEAVE_BELOW;
    }

    Lodging lodging(Run run) {
        Hero hero = run.hero();
        boolean hurt = hero.hp() < hero.maxHp() || hero.mana() < hero.maxMana();
        return style.careful() && hurt && run.canAfford(Lodging.TAVERN) ? Lodging.TAVERN : Lodging.CAMP;
    }

    void spendPoints(Hero hero) {
        while (hero.points() > 0) {
            if (hero.canApplyGrowth()) {
                hero.applyGrowth();
            } else {
                hero.raise(Attribute.VITALITY);
            }
        }
    }

    private Optional<ItemType> stoneAgainst(Affinities affinities) {
        return Arrays.stream(ItemType.values())
                .filter(type -> type.item().effect() instanceof ItemEffect.Blast blast
                        && affinities.against(blast.type()) == Affinity.WEAK)
                .min(Comparator.comparingInt(ItemType::price));
    }

    private void upgrade(Run run, Equipment equipment) {
        Hero hero = run.hero();
        Equipment current = equipment instanceof Weapon ? hero.weapon() : hero.armor();
        Ware ware = new Ware.Gear(equipment);
        if (current.tier().ordinal() < equipment.tier().ordinal() && run.canBuy(ware)) {
            run.buy(ware, 1, GameLog.silent());
            run.equip(equipment, GameLog.silent());
        }
    }

    private void stock(Run run, ItemType type, int wanted) {
        Ware ware = new Ware.Consumable(type);
        while (run.hero().bag().count(type.item()) < wanted && run.canBuy(ware)) {
            run.buy(ware, 1, GameLog.silent());
        }
    }

    private void drink(Run run, ItemType type, BooleanSupplier needed) {
        Item item = type.item();
        while (needed.getAsBoolean() && run.hero().canUse(item)) {
            run.use(item, GameLog.silent());
        }
    }
}
