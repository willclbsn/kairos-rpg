package kairos.game;

import kairos.combat.Battle;
import kairos.combat.BattleLog;
import kairos.combat.Combatant;
import kairos.combat.EnemyTactic;
import kairos.combat.Ending;
import kairos.combat.Item;
import kairos.combat.Resolver;
import kairos.combat.Side;
import kairos.combat.Tactic;
import kairos.content.Drop;
import kairos.content.Dungeon;
import kairos.content.EnemyType;
import kairos.content.Equipment;
import kairos.content.ItemType;
import kairos.content.Loot;
import kairos.content.Material;
import kairos.content.Reward;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class Run {

    public static final int ACTIONS_PER_DAY = 3;
    public static final int LAST_DAY = 15;

    private final Hero hero;
    private final Dice dice;
    private final Tactic tactic;
    private final BattleLog battleLog;
    private final Shop shop;
    private int day = 1;
    private int actionsLeft = ACTIONS_PER_DAY;
    private boolean won;
    private boolean timeUp;

    public Run(Hero hero, Dice dice, Tactic tactic, BattleLog battleLog) {
        this.hero = hero;
        this.dice = dice;
        this.tactic = tactic;
        this.battleLog = battleLog;
        this.shop = new Shop(hero.characterClass());
    }

    public boolean over() {
        return won || timeUp || !hero.alive();
    }

    public boolean timeUp() {
        return timeUp;
    }

    public boolean onLastDay() {
        return day == LAST_DAY;
    }

    public Dungeon finalDungeon() {
        return Location.DUNGEON.dungeons().getLast();
    }

    public boolean won() {
        return won;
    }

    public boolean canPerform(Activity activity) {
        return !over() && !onLastDay() && activity.cost() <= actionsLeft;
    }

    public void perform(Activity activity, GameLog log) {
        if (!canPerform(activity)) {
            throw new IllegalStateException("Cannot perform " + activity + " now");
        }
        actionsLeft -= activity.cost();
        for (int draw = 0; draw < activity.draws() && !over(); draw++) {
            drawEvent(activity.events(), activity.location(), log);
        }
    }

    public boolean canEnterDungeon() {
        return !over() && actionsLeft == ACTIONS_PER_DAY;
    }

    public Expedition enter(Dungeon dungeon) {
        if (!canEnterDungeon()) {
            throw new IllegalStateException("The dungeon only opens with every action of the day left");
        }
        actionsLeft = 0;
        return new Expedition(this, dungeon, dice);
    }

    public boolean canAfford(Lodging lodging) {
        return hero.canPay(lodging.cost());
    }

    public void spendNight(Lodging lodging, GameLog log) {
        if (over() || onLastDay() || !canAfford(lodging)) {
            throw new IllegalStateException("Cannot spend the night at " + lodging);
        }
        hero.pay(lodging.cost());
        log.record(new GameEvent.NightSpent(lodging));
        recover(lodging.percent(), log);
        day++;
        actionsLeft = ACTIONS_PER_DAY;
        shop.restock();
        log.record(new GameEvent.DayStarted(day));
    }

    public boolean canBuy(Ware ware) {
        return buyable(ware) > 0;
    }

    public int buyable(Ware ware) {
        if (over() || shop.locked(ware, hero.level())) {
            return 0;
        }
        int units = Math.min(shop.left(ware), hero.gold() / ware.price());
        return ware instanceof Ware.Consumable consumable ? Math.min(units, consumable.type().room(hero.bag())) : units;
    }

    public boolean fits(Ware ware) {
        return !(ware instanceof Ware.Consumable consumable) || consumable.type().fitsIn(hero.bag());
    }

    public void buy(Ware ware, int quantity, GameLog log) {
        if (quantity < 1 || quantity > buyable(ware)) {
            throw new IllegalStateException("Cannot buy " + quantity + " of " + ware + " now");
        }
        for (int unit = 0; unit < quantity; unit++) {
            shop.take(ware);
            switch (ware) {
                case Ware.Consumable consumable -> hero.bag().add(consumable.type().item(), 1);
                case Ware.Gear gear -> hero.store(gear.equipment());
            }
        }
        hero.pay(ware.price() * quantity);
        log.record(new GameEvent.Bought(ware, quantity, ware.price() * quantity));
    }

    public List<Ware> belongings() {
        List<Ware> wares = new ArrayList<>();
        for (Item item : hero.bag().items()) {
            ItemType.of(item).map(Ware.Consumable::new).ifPresent(wares::add);
        }
        hero.stash().stream().distinct().map(Ware.Gear::new).forEach(wares::add);
        return wares;
    }

    public int owned(Ware ware) {
        return switch (ware) {
            case Ware.Consumable consumable -> hero.bag().count(consumable.type().item());
            case Ware.Gear gear -> Collections.frequency(hero.stash(), gear.equipment());
        };
    }

    public boolean canSell(Ware ware) {
        return !over() && ware.sellable() && owned(ware) > 0;
    }

    public void sell(Ware ware, int quantity, GameLog log) {
        if (!canSell(ware) || quantity < 1 || quantity > owned(ware)) {
            throw new IllegalStateException("Cannot sell " + quantity + " of " + ware + " now");
        }
        for (int unit = 0; unit < quantity; unit++) {
            switch (ware) {
                case Ware.Consumable consumable -> hero.bag().take(consumable.type().item());
                case Ware.Gear gear -> hero.discard(gear.equipment());
            }
        }
        hero.earn(ware.salePrice() * quantity);
        log.record(new GameEvent.Sold(ware, quantity, ware.salePrice() * quantity));
    }

    public void use(Item item, GameLog log) {
        if (over()) {
            throw new IllegalStateException("The run is over");
        }
        Hero.Recovery recovery = hero.use(item);
        log.record(new GameEvent.ItemUsed(item));
        log.record(new GameEvent.Recovered(recovery.hp(), recovery.mana()));
    }

    public void equip(Equipment equipment, GameLog log) {
        if (over()) {
            throw new IllegalStateException("The run is over");
        }
        hero.equip(equipment);
        log.record(new GameEvent.Equipped(equipment));
    }

    public Hero hero() {
        return hero;
    }

    public Shop shop() {
        return shop;
    }

    public int day() {
        return day;
    }

    public int actionsLeft() {
        return actionsLeft;
    }

    void drawEvent(EventTable events, Location location, GameLog log) {
        Event event = events.roll(dice);
        log.record(new GameEvent.EventDrawn(event));
        event.effects().forEach(effect -> apply(effect, location, log));
    }

    Ending fight(EnemyType type, GameLog log) {
        int size = type.rollGroupSize(dice);
        Combatant fighter = hero.fighter();
        Side heroes = Side.heroes(List.of(fighter), hero.bag(), tactic);
        Side enemies = type.group(size, new EnemyTactic(dice));
        Ending ending = new Battle(heroes, enemies, new Resolver(dice), battleLog).fight().ending();
        hero.afterBattle(fighter);
        log.record(new GameEvent.BattleEnded(ending));
        switch (ending) {
            case VICTORY -> collect(type.reward(), size, log);
            case ESCAPE -> payToll(type.reward(), log);
            case DEFEAT -> log.record(new GameEvent.Died(day, hero.level()));
            case UNFINISHED -> {
            }
        }
        return ending;
    }

    void win() {
        won = true;
    }

    void runOutOfTime() {
        timeUp = true;
    }

    private void apply(Effect effect, Location location, GameLog log) {
        switch (effect) {
            case Effect.Experience experience -> gainExperience(dice.between(experience.min(), experience.max()), log);
            case Effect.Coins coins -> earn(dice.between(coins.min(), coins.max()), log);
            case Effect.Find find -> {
                ItemType type = dice.pick(find.items());
                if (type.fitsIn(hero.bag())) {
                    hero.bag().add(type.item(), 1);
                    log.record(new GameEvent.ItemFound(type.item()));
                } else {
                    int gold = new Ware.Consumable(type).salePrice();
                    hero.earn(gold);
                    log.record(new GameEvent.NoRoomForItem(type.item(), gold));
                }
            }
            case Effect.Recover recover -> recover(recover.percent(), log);
            case Effect.Collect collect -> sellMaterials(collect.material(), dice.between(collect.min(), collect.max()), log);
            case Effect.Setback setback -> {
                int lost = hero.lose(setback.percent());
                if (lost > 0) {
                    log.record(new GameEvent.HealthLost(lost));
                }
            }
            case Effect.Fight fight -> fight(location.rollEnemy(dice), log);
            case Effect.Clue clue -> takeNote(log);
            case Effect.Hunt hunt -> {
                Location ground = dice.pick(Location.huntingGrounds());
                if (fight(ground.rollEnemy(dice), log) == Ending.VICTORY) {
                    log.record(new GameEvent.BountyPaid());
                    earn(dice.between(hunt.minGold(), hunt.maxGold()), log);
                    gainExperience(hunt.experience(), log);
                }
            }
        }
    }

    private void collect(Reward reward, int defeated, GameLog log) {
        earn(reward.gold() * defeated, log);
        for (Drop drop : reward.drops()) {
            int found = 0;
            for (int enemy = 0; enemy < defeated; enemy++) {
                if (dice.chance(drop.chance())) {
                    found++;
                }
            }
            if (found > 0) {
                pickUp(drop.loot(), found, log);
            }
        }
        gainExperience(reward.experience() * defeated, log);
    }

    private void pickUp(Loot loot, int count, GameLog log) {
        switch (loot) {
            case Material material -> sellMaterials(material, count, log);
            case Equipment equipment -> {
                for (int found = 0; found < count; found++) {
                    hero.store(equipment);
                    log.record(new GameEvent.EquipmentFound(equipment));
                }
            }
        }
    }

    private void takeNote(GameLog log) {
        Optional<String> note = Location.DUNGEON.dungeons().stream()
                .flatMap(dungeon -> dungeon.notes().stream())
                .filter(candidate -> !hero.knows(candidate))
                .findFirst();
        if (note.isPresent()) {
            hero.takeNote(note.get());
            log.record(new GameEvent.NoteTaken(note.get()));
        } else {
            log.record(new GameEvent.NothingNew());
        }
    }

    private void payToll(Reward reward, GameLog log) {
        int stolen = Math.min(hero.gold(), reward.theft());
        if (stolen > 0) {
            hero.pay(stolen);
            log.record(new GameEvent.GoldStolen(stolen));
        }
    }

    private void earn(int amount, GameLog log) {
        hero.earn(amount);
        log.record(new GameEvent.GoldGained(amount));
    }

    private void sellMaterials(Material material, int count, GameLog log) {
        int gold = count * material.price();
        hero.earn(gold);
        log.record(new GameEvent.MaterialsSold(material, count, gold));
    }

    private void gainExperience(int amount, GameLog log) {
        int before = hero.level();
        hero.gainExperience(amount);
        log.record(new GameEvent.ExperienceGained(amount));
        for (int level = before + 1; level <= hero.level(); level++) {
            log.record(new GameEvent.LevelReached(level));
        }
    }

    private void recover(int percent, GameLog log) {
        Hero.Recovery recovery = hero.recover(percent);
        log.record(new GameEvent.Recovered(recovery.hp(), recovery.mana()));
    }
}
