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
import kairos.content.EnemyType;
import kairos.content.Material;
import kairos.content.Reward;

import java.util.List;

public final class Run {

    public static final int ACTIONS_PER_DAY = 3;

    private final Hero hero;
    private final Dice dice;
    private final Tactic tactic;
    private final BattleLog battleLog;
    private int day = 1;
    private int actionsLeft = ACTIONS_PER_DAY;

    public Run(Hero hero, Dice dice, Tactic tactic, BattleLog battleLog) {
        this.hero = hero;
        this.dice = dice;
        this.tactic = tactic;
        this.battleLog = battleLog;
    }

    public boolean over() {
        return !hero.alive();
    }

    public boolean canPerform(Activity activity) {
        return !over() && activity.cost() <= actionsLeft;
    }

    public void perform(Activity activity, GameLog log) {
        if (!canPerform(activity)) {
            throw new IllegalStateException("Cannot perform " + activity + " now");
        }
        actionsLeft -= activity.cost();
        for (int draw = 0; draw < activity.draws() && !over(); draw++) {
            Event event = activity.events().roll(dice);
            log.record(new GameEvent.EventDrawn(event));
            event.effects().forEach(effect -> apply(effect, activity, log));
        }
    }

    public boolean canAfford(Lodging lodging) {
        return hero.canPay(lodging.cost());
    }

    public void spendNight(Lodging lodging, GameLog log) {
        if (over() || !canAfford(lodging)) {
            throw new IllegalStateException("Cannot spend the night at " + lodging);
        }
        hero.pay(lodging.cost());
        log.record(new GameEvent.NightSpent(lodging));
        recover(lodging.percent(), log);
        day++;
        actionsLeft = ACTIONS_PER_DAY;
        log.record(new GameEvent.DayStarted(day));
    }

    public Hero hero() {
        return hero;
    }

    public int day() {
        return day;
    }

    public int actionsLeft() {
        return actionsLeft;
    }

    private void apply(Effect effect, Activity activity, GameLog log) {
        switch (effect) {
            case Effect.Experience experience -> gainExperience(dice.between(experience.min(), experience.max()), log);
            case Effect.Coins coins -> earn(dice.between(coins.min(), coins.max()), log);
            case Effect.Find find -> {
                Item item = dice.pick(find.items()).item();
                hero.bag().add(item, 1);
                log.record(new GameEvent.ItemFound(item));
            }
            case Effect.Recover recover -> recover(recover.percent(), log);
            case Effect.Collect collect -> sell(collect.material(), dice.between(collect.min(), collect.max()), log);
            case Effect.Setback setback -> {
                int lost = hero.lose(setback.percent());
                if (lost > 0) {
                    log.record(new GameEvent.HealthLost(lost));
                }
            }
            case Effect.Fight fight -> fight(activity.location().rollEnemy(dice), log);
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

    private Ending fight(EnemyType type, GameLog log) {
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
                sell(drop.material(), found, log);
            }
        }
        gainExperience(reward.experience() * defeated, log);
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

    private void sell(Material material, int count, GameLog log) {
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
