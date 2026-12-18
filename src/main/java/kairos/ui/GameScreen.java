package kairos.ui;

import kairos.combat.Attribute;
import kairos.combat.Attributes;
import kairos.combat.Resolver;
import kairos.content.CharacterClass;
import kairos.game.Activity;
import kairos.game.Dice;
import kairos.game.GameEvent;
import kairos.game.Hero;
import kairos.game.Location;
import kairos.game.Lodging;
import kairos.game.Run;
import kairos.game.Service;
import kairos.i18n.Messages;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class GameScreen {

    private static final List<CharacterClass> PLAYABLE = List.of(CharacterClass.WARRIOR, CharacterClass.MAGE);
    private static final int BACK = 0;
    private static final int YES = 1;
    private static final int FULL = 100;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;
    private final Dice dice;
    private final Wording wording;
    private final ShopScreen shop;
    private final InventoryScreen inventory;

    public GameScreen(Terminal terminal, Messages messages, Style style, Dice dice) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
        this.dice = dice;
        this.wording = new Wording(messages);
        this.shop = new ShopScreen(terminal, messages, style, wording);
        this.inventory = new InventoryScreen(terminal, messages, style, wording);
    }

    public void play() {
        try {
            Optional<CharacterClass> chosen = chooseClass();
            if (chosen.isPresent()) {
                BattleScreen battle = new BattleScreen(terminal, messages, style, new Resolver(dice));
                explore(new Run(Hero.start(chosen.get()), dice, battle, battle));
            }
        } catch (InputClosedException closed) {
            terminal.blankLine();
        }
    }

    private Optional<CharacterClass> chooseClass() {
        CharacterClass[] classes = CharacterClass.values();
        while (true) {
            terminal.blankLine();
            terminal.show(style.bold(messages.get("game.choose-class")));
            for (int i = 0; i < classes.length; i++) {
                String name = messages.get(classes[i].nameKey());
                if (PLAYABLE.contains(classes[i])) {
                    terminal.show(option(i + 1, messages.get("game.class-line", name, messages.get(classes[i].nameKey() + ".description"))));
                } else {
                    terminal.show(style.muted(option(i + 1, name) + " " + messages.get("tag.coming-soon")));
                }
            }
            terminal.show(option(BACK, messages.get("menu.back")));
            int choice = read(BACK, classes.length);
            if (choice == BACK) {
                return Optional.empty();
            }
            if (PLAYABLE.contains(classes[choice - 1])) {
                return Optional.of(classes[choice - 1]);
            }
            terminal.show(messages.get("menu.unavailable"));
        }
    }

    private void explore(Run run) {
        showDay(run.day());
        Location[] locations = Location.values();
        int bag = locations.length + 1;
        int endDay = locations.length + 2;
        while (true) {
            if (run.over()) {
                return;
            }
            if (run.actionsLeft() == 0) {
                spendNight(run);
                continue;
            }
            terminal.blankLine();
            terminal.show(status(run));
            for (int i = 0; i < locations.length; i++) {
                String line = option(i + 1, messages.get(locations[i].nameKey()));
                terminal.show(open(locations[i]) ? line : style.muted(line + " " + messages.get("tag.coming-soon")));
            }
            terminal.show(option(bag, messages.get("game.inventory")));
            terminal.show(option(endDay, messages.get("game.end-day")));
            terminal.show(option(BACK, messages.get("game.quit")));
            int choice = read(BACK, endDay);
            if (choice == BACK) {
                if (confirm(messages.get("game.confirm-quit"))) {
                    return;
                }
            } else if (choice == bag) {
                inventory.open(run, this::record);
            } else if (choice == endDay) {
                if (confirm(messages.get("game.confirm-end-day", run.actionsLeft()))) {
                    spendNight(run);
                }
            } else {
                visit(run, locations[choice - 1]);
            }
        }
    }

    private boolean open(Location location) {
        return !location.activities().isEmpty() || !location.services().isEmpty();
    }

    private void visit(Run run, Location location) {
        List<Activity> activities = location.activities();
        List<Service> services = location.services();
        if (!open(location)) {
            terminal.show(messages.get("menu.unavailable"));
            return;
        }
        terminal.blankLine();
        terminal.show(style.bold(messages.get(location.nameKey())));
        for (int i = 0; i < activities.size(); i++) {
            Activity activity = activities.get(i);
            String line = option(i + 1, messages.get("game.activity-line", messages.get(activity.nameKey()), activity.cost()));
            terminal.show(run.canPerform(activity) ? line : style.muted(line + " " + messages.get("tag.no-actions")));
        }
        for (int i = 0; i < services.size(); i++) {
            terminal.show(option(activities.size() + i + 1, messages.get("game.service-line", messages.get(services.get(i).nameKey()))));
        }
        terminal.show(option(BACK, messages.get("menu.back")));
        int choice = read(BACK, activities.size() + services.size());
        if (choice == BACK) {
            return;
        }
        if (choice > activities.size()) {
            serve(run, services.get(choice - activities.size() - 1));
            return;
        }
        Activity activity = activities.get(choice - 1);
        if (!run.canPerform(activity)) {
            terminal.show(messages.get("error.no-actions"));
            return;
        }
        run.perform(activity, this::record);
        if (!run.over()) {
            distribute(run.hero());
        }
    }

    private void serve(Run run, Service service) {
        switch (service) {
            case SHOP -> shop.open(run, this::record);
        }
    }

    private void distribute(Hero hero) {
        Attribute[] attributes = Attribute.values();
        int growth = attributes.length + 1;
        while (hero.points() > 0) {
            terminal.blankLine();
            terminal.show(messages.get("game.points", hero.points()));
            for (int i = 0; i < attributes.length; i++) {
                terminal.show(option(i + 1, messages.get("game.attribute-line", messages.get(attributes[i].nameKey()), hero.attributes().get(attributes[i]))));
            }
            String line = option(growth, messages.get("game.growth", growthText(hero.characterClass().growth())));
            terminal.show(hero.canApplyGrowth() ? line : style.muted(line + " " + messages.get("tag.whole-levels")));
            int choice = read(1, growth);
            Attributes before = hero.attributes();
            if (choice < growth) {
                hero.raise(attributes[choice - 1]);
            } else if (hero.canApplyGrowth()) {
                hero.applyGrowth();
            } else {
                terminal.show(messages.get("error.whole-levels"));
            }
            showRaised(before, hero.attributes());
        }
    }

    private void showRaised(Attributes before, Attributes after) {
        for (Attribute attribute : Attribute.values()) {
            if (after.get(attribute) != before.get(attribute)) {
                terminal.show(messages.get("game.raised", messages.get(attribute.nameKey()), after.get(attribute)));
            }
        }
    }

    private String growthText(Attributes growth) {
        List<String> parts = new ArrayList<>();
        for (Attribute attribute : Attribute.values()) {
            if (growth.get(attribute) > 0) {
                parts.add(messages.get("game.growth-part", growth.get(attribute), messages.get(attribute.nameKey())));
            }
        }
        return String.join(", ", parts);
    }

    private void spendNight(Run run) {
        terminal.blankLine();
        terminal.show(style.bold(messages.get("game.night", run.day())));
        Lodging[] lodgings = Lodging.values();
        for (int i = 0; i < lodgings.length; i++) {
            Lodging lodging = lodgings[i];
            String line = option(i + 1, messages.get("game.lodging-line",
                    messages.get(lodging.nameKey()), recoveryText(run.hero(), lodging.percent()), costText(lodging.cost())));
            terminal.show(run.canAfford(lodging) ? line : style.muted(line + " " + messages.get("tag.no-gold")));
        }
        while (true) {
            Lodging lodging = lodgings[read(1, lodgings.length) - 1];
            if (run.canAfford(lodging)) {
                terminal.blankLine();
                run.spendNight(lodging, this::record);
                return;
            }
            terminal.show(messages.get("error.no-gold"));
        }
    }

    private String recoveryText(Hero hero, int percent) {
        String suffix = hero.maxMana() > 0 ? "-mana" : "";
        return percent == FULL ? messages.get("game.recovers-all" + suffix) : messages.get("game.recovers-share" + suffix, percent);
    }

    private String costText(int cost) {
        return cost == 0 ? messages.get("game.free") : messages.get("game.gold-cost", cost);
    }

    private void record(GameEvent event) {
        switch (event) {
            case GameEvent.DayStarted started -> showDay(started.day());
            case GameEvent.EventDrawn drawn -> {
                terminal.blankLine();
                terminal.show(messages.get(drawn.event().nameKey()));
            }
            case GameEvent.ExperienceGained gained -> terminal.show(messages.get("game.experience", gained.amount()));
            case GameEvent.LevelReached reached -> terminal.show(style.bold(messages.get("game.level-up", reached.level())));
            case GameEvent.GoldGained gained -> terminal.show(messages.get("game.gold", gained.amount()));
            case GameEvent.ItemFound found -> terminal.show(messages.get("game.item", messages.get(found.item().nameKey())));
            case GameEvent.MaterialsSold sold -> terminal.show(messages.get("game.materials",
                    messages.get(sold.material().nameKey(), sold.count()), sold.gold()));
            case GameEvent.EquipmentFound found -> terminal.show(messages.get("game.equipment", wording.equipment(found.equipment())));
            case GameEvent.HealthLost lost -> terminal.show(messages.get("game.health-lost", lost.amount()));
            case GameEvent.Recovered recovered -> terminal.show(recoveredText(recovered));
            case GameEvent.BattleEnded ended -> {
                terminal.blankLine();
                terminal.show(style.bold(messages.get("battle.ending." + ended.ending().name().toLowerCase())));
            }
            case GameEvent.BountyPaid bounty -> terminal.show(messages.get("game.bounty"));
            case GameEvent.GoldStolen stolen -> terminal.show(messages.get("game.gold-stolen", stolen.amount()));
            case GameEvent.Died died -> {
                terminal.blankLine();
                terminal.show(style.bold(messages.get("game.over")));
                terminal.show(messages.get("game.died", died.day(), died.level()));
            }
            case GameEvent.NightSpent spent -> terminal.show(messages.get(spent.lodging().nameKey() + ".night"));
            case GameEvent.Bought bought -> terminal.show(messages.get("shop.bought", wording.ware(bought.ware()), bought.gold()));
            case GameEvent.Sold sold -> terminal.show(messages.get("shop.sold", wording.ware(sold.ware()), sold.gold()));
            case GameEvent.ItemUsed used -> terminal.show(messages.get("game.used", messages.get(used.item().nameKey())));
            case GameEvent.Equipped equipped -> terminal.show(messages.get("game.equipped", wording.equipment(equipped.equipment())));
        }
    }

    private String recoveredText(GameEvent.Recovered recovered) {
        if (recovered.hp() == 0 && recovered.mana() == 0) {
            return messages.get("game.recovered-nothing");
        }
        if (recovered.mana() == 0) {
            return messages.get("game.recovered", recovered.hp());
        }
        if (recovered.hp() == 0) {
            return messages.get("game.recovered-only-mana", recovered.mana());
        }
        return messages.get("game.recovered-mana", recovered.hp(), recovered.mana());
    }

    private String status(Run run) {
        Hero hero = run.hero();
        String key = hero.maxMana() > 0 ? "game.status-mana" : "game.status";
        return messages.get(key, messages.get(hero.characterClass().nameKey()), hero.level(), hero.experience(),
                hero.experienceToNextLevel(), hero.hp(), hero.maxHp(), hero.gold(), run.actionsLeft(), Run.ACTIONS_PER_DAY,
                hero.mana(), hero.maxMana());
    }

    private void showDay(int day) {
        terminal.blankLine();
        terminal.show(style.bold(messages.get("game.day", day)));
    }

    private boolean confirm(String question) {
        terminal.show(question);
        terminal.show(option(YES, messages.get("option.yes")));
        terminal.show(option(BACK, messages.get("option.no")));
        return read(BACK, YES) == YES;
    }

    private String option(int number, String text) {
        return number + " - " + text;
    }

    private int read(int min, int max) {
        return terminal.readNumber(min, max).orElseThrow(InputClosedException::new);
    }
}
