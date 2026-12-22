package kairos.ui;

import kairos.content.ItemType;
import kairos.game.GameLog;
import kairos.game.Run;
import kairos.game.Shop;
import kairos.game.Ware;
import kairos.i18n.Messages;

import java.util.List;
import java.util.Optional;

final class ShopScreen {

    private static final int BACK = 0;
    private static final int BUY = 1;
    private static final int SELL = 2;
    private static final int YES = 1;

    private final Terminal terminal;
    private final Messages messages;
    private final Style style;
    private final Wording wording;

    ShopScreen(Terminal terminal, Messages messages, Style style, Wording wording) {
        this.terminal = terminal;
        this.messages = messages;
        this.style = style;
        this.wording = wording;
    }

    void open(Run run, GameLog log) {
        while (true) {
            terminal.blankLine();
            terminal.show(style.bold(messages.get("shop.title", run.hero().gold())));
            terminal.show(option(BUY, messages.get("shop.buy")));
            terminal.show(option(SELL, messages.get("shop.sell")));
            terminal.show(option(BACK, messages.get("menu.back")));
            int choice = read(BACK, SELL);
            if (choice == BACK) {
                return;
            }
            if (choice == BUY) {
                buy(run, log);
            } else {
                sell(run, log);
            }
        }
    }

    private void buy(Run run, GameLog log) {
        List<Ware> wares = run.shop().wares();
        while (true) {
            terminal.blankLine();
            terminal.show(style.bold(messages.get("shop.buy-title", run.hero().gold())));
            for (int i = 0; i < wares.size(); i++) {
                Ware ware = wares.get(i);
                if (i == 0 || ware.getClass() != wares.get(i - 1).getClass()) {
                    terminal.show(messages.get(ware instanceof Ware.Consumable ? "section.consumables" : "section.gear"));
                }
                String line = option(i + 1, messages.get("shop.ware-line",
                        wording.ware(ware), wording.effect(ware), ware.price(), run.shop().left(ware)));
                terminal.show(refusal(run, ware).map(refusal -> style.muted(line + " " + text(refusal.tag()))).orElse(line));
            }
            terminal.show(option(BACK, messages.get("menu.back")));
            int choice = read(BACK, wares.size());
            if (choice == BACK) {
                return;
            }
            Ware ware = wares.get(choice - 1);
            Optional<Refusal> refusal = refusal(run, ware);
            if (refusal.isPresent()) {
                terminal.show(text(refusal.get().error()));
                continue;
            }
            int quantity = quantity(run.buyable(ware));
            if (quantity == BACK) {
                continue;
            }
            run.buy(ware, quantity, log);
            if (ware instanceof Ware.Gear gear && run.hero().canEquip(gear.equipment()) && confirm(messages.get("shop.equip-now", wording.equipment(gear.equipment())))) {
                run.equip(gear.equipment(), log);
            }
        }
    }

    private void sell(Run run, GameLog log) {
        while (true) {
            List<Ware> wares = run.belongings();
            if (wares.isEmpty()) {
                terminal.show(messages.get("shop.nothing-to-sell"));
                return;
            }
            terminal.blankLine();
            terminal.show(style.bold(messages.get("shop.sell-title", run.hero().gold())));
            for (int i = 0; i < wares.size(); i++) {
                Ware ware = wares.get(i);
                terminal.show(ware.sellable()
                        ? option(i + 1, messages.get("shop.sell-line", wording.ware(ware), run.owned(ware), ware.salePrice()))
                        : style.muted(option(i + 1, messages.get("shop.keep-line", wording.ware(ware), run.owned(ware)))
                        + " " + messages.get("tag.not-sold")));
            }
            terminal.show(option(BACK, messages.get("menu.back")));
            int choice = read(BACK, wares.size());
            if (choice == BACK) {
                return;
            }
            Ware ware = wares.get(choice - 1);
            if (!run.canSell(ware)) {
                terminal.show(messages.get("error.not-sold"));
                continue;
            }
            int quantity = quantity(run.owned(ware));
            if (quantity == BACK) {
                continue;
            }
            run.sell(ware, quantity, log);
        }
    }

    private int quantity(int max) {
        if (max == 1) {
            return 1;
        }
        terminal.show(messages.get("shop.how-many", max));
        return read(BACK, max);
    }

    private Optional<Refusal> refusal(Run run, Ware ware) {
        Shop shop = run.shop();
        if (shop.left(ware) == 0) {
            return Optional.of(Refusal.SOLD_OUT);
        }
        if (shop.locked(ware, run.hero().level())) {
            return Optional.of(Refusal.LOCKED);
        }
        if (!run.fits(ware)) {
            return Optional.of(Refusal.BAG_FULL);
        }
        if (!run.hero().canPay(ware.price())) {
            return Optional.of(Refusal.NO_GOLD);
        }
        return Optional.empty();
    }

    private String text(String key) {
        return messages.get(key, Shop.GOOD_TIER_LEVEL, ItemType.STONE_LIMIT);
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

    private enum Refusal {
        SOLD_OUT("tag.sold-out", "error.sold-out"),
        LOCKED("tag.level", "error.level"),
        BAG_FULL("tag.bag-full", "error.bag-full"),
        NO_GOLD("tag.no-gold", "error.no-gold");

        private final String tag;
        private final String error;

        Refusal(String tag, String error) {
            this.tag = tag;
            this.error = error;
        }

        String tag() {
            return tag;
        }

        String error() {
            return error;
        }
    }
}
