package kairos.game;

import kairos.combat.Item;

public final class Run {

    public static final int ACTIONS_PER_DAY = 3;

    private final Hero hero;
    private final Dice dice;
    private int day = 1;
    private int actionsLeft = ACTIONS_PER_DAY;

    public Run(Hero hero, Dice dice) {
        this.hero = hero;
        this.dice = dice;
    }

    public boolean canPerform(Activity activity) {
        return activity.cost() <= actionsLeft;
    }

    public void perform(Activity activity, GameLog log) {
        if (!canPerform(activity)) {
            throw new IllegalStateException("Not enough actions left for " + activity);
        }
        actionsLeft -= activity.cost();
        Event event = activity.events().roll(dice);
        log.record(new GameEvent.EventDrawn(event));
        event.effects().forEach(effect -> apply(effect, log));
    }

    public boolean canAfford(Lodging lodging) {
        return hero.canPay(lodging.cost());
    }

    public void spendNight(Lodging lodging, GameLog log) {
        if (!canAfford(lodging)) {
            throw new IllegalStateException("Not enough gold for " + lodging);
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

    private void apply(Effect effect, GameLog log) {
        switch (effect) {
            case Effect.Experience experience -> gainExperience(dice.between(experience.min(), experience.max()), log);
            case Effect.Coins coins -> {
                int amount = dice.between(coins.min(), coins.max());
                hero.earn(amount);
                log.record(new GameEvent.GoldGained(amount));
            }
            case Effect.Find find -> {
                Item item = dice.pick(find.items()).item();
                hero.bag().add(item, 1);
                log.record(new GameEvent.ItemFound(item));
            }
            case Effect.Recover recover -> recover(recover.percent(), log);
        }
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
