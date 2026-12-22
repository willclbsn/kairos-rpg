package kairos.ui;

import kairos.combat.Action;
import kairos.combat.BattleLog;
import kairos.combat.Tactic;
import kairos.content.CharacterClass;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.content.WeaponFamily;
import kairos.game.GameEvent;
import kairos.game.Hero;
import kairos.game.Run;
import kairos.game.Ware;
import kairos.i18n.Language;
import kairos.i18n.Messages;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopScreenTest {

    private static final Messages MESSAGES = Messages.load(Language.PORTUGUESE);
    private static final Tactic ATTACK = (actor, own, foes) -> new Action.Attack(foes.living().getFirst());

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final List<GameEvent> events = new ArrayList<>();

    @Test
    void soldOutWaresStayVisibleButCannotBeBought() {
        Run run = run(CharacterClass.WARRIOR);
        run.hero().earn(200);
        open(run, "1\n3\n3\n0\n0\n");
        String text = text();
        assertTrue(text.contains("3 - Poção de Vida Grande (recupera 200 de vida): 120 de ouro [esgotado]"));
        assertTrue(text.contains(MESSAGES.get("error.sold-out")));
        assertEquals(1, events.size());
    }

    @Test
    void aThirdStoneOfTheSameKindDoesNotFitInTheBag() {
        Run run = run(CharacterClass.WARRIOR);
        run.hero().bag().add(ItemType.SMALL_LIGHTNING_STONE.item(), 2);
        open(run, "1\n14\n0\n0\n");
        String text = text();
        assertTrue(text.contains("14 - Pedra Pequena de Raio (30 de dano de raio): 25 de ouro, restam 2 [bolsa cheia]\n"));
        assertTrue(text.contains("15 - Pedra Pequena de Vento (30 de dano de vento): 25 de ouro, restam 2\n"));
        assertTrue(text.contains("Cabem no máximo 2 de cada pedra na bolsa."));
        assertEquals(List.of(), events);
    }

    @Test
    void goodGearAsksForLevelFive() {
        Run run = run(CharacterClass.MAGE);
        run.hero().earn(500);
        open(run, "1\n18\n0\n0\n");
        String text = text();
        assertTrue(text.contains("16 - Cajado de Aprendiz (+1 de magia, +1 de ataque): 30 de ouro, resta 1"));
        assertTrue(text.contains("18 - Cajado de Mestre (+6 de magia, +1 de ataque): 220 de ouro, resta 1 [nível 5]"));
        assertTrue(text.contains(MESSAGES.get("error.level", 5)));
        assertEquals(List.of(), events);
    }

    @Test
    void storedGearSellsForHalfThePrice() {
        Run run = run(CharacterClass.WARRIOR);
        Weapon dagger = new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE);
        run.hero().store(dagger);
        open(run, "2\n2\n0\n0\n");
        String text = text();
        assertTrue(text.contains("Vender | Ouro 50"));
        assertTrue(text.contains("2 - Adaga de Ferro x1: 45 de ouro"));
        assertEquals(List.of(new GameEvent.Sold(new Ware.Gear(dagger), 1, 45)), events);
        assertEquals(95, run.hero().gold());
    }

    @Test
    void buyingAsksHowManyWhenMoreThanOneUnitIsPossible() {
        Run run = run(CharacterClass.WARRIOR);
        open(run, "1\n1\n0\n1\n3\n0\n0\n");
        String text = text();
        assertTrue(text.contains("Quantas unidades? De 1 a 3, ou 0 para voltar."));
        assertEquals(List.of(new GameEvent.Bought(new Ware.Consumable(ItemType.SMALL_HEALTH_POTION), 3, 45)), events);
        assertEquals(5, run.hero().gold());
    }

    @Test
    void sellingAsksHowManyWhenThereIsMoreThanOne() {
        Run run = run(CharacterClass.WARRIOR);
        open(run, "2\n1\n2\n0\n");
        String text = text();
        assertTrue(text.contains("1 - Poção de Vida Pequena x2: 7 de ouro"));
        assertTrue(text.contains("Quantas unidades? De 1 a 2, ou 0 para voltar."));
        assertEquals(List.of(new GameEvent.Sold(new Ware.Consumable(ItemType.SMALL_HEALTH_POTION), 2, 14)), events);
        assertEquals(64, run.hero().gold());
    }

    @Test
    void theShopRefusesGreatGear() {
        Run run = run(CharacterClass.WARRIOR);
        run.hero().store(new Weapon(WeaponFamily.MACE, Tier.GREAT));
        open(run, "2\n2\n0\n0\n");
        String text = text();
        assertTrue(text.contains("2 - Maça de Adamante x1 [a loja não compra]"));
        assertTrue(text.contains(MESSAGES.get("error.not-sold")));
        assertEquals(List.of(), events);
    }

    @Test
    void thereIsNothingToSellWithAnEmptyBag() {
        Run run = run(CharacterClass.WARRIOR);
        Hero hero = run.hero();
        hero.bag().take(ItemType.SMALL_HEALTH_POTION.item());
        hero.bag().take(ItemType.SMALL_HEALTH_POTION.item());
        open(run, "2\n0\n");
        assertTrue(text().contains(MESSAGES.get("shop.nothing-to-sell")));
    }

    private Run run(CharacterClass characterClass) {
        return new Run(Hero.start(characterClass), TestDice.lucky(), ATTACK, BattleLog.silent());
    }

    private void open(Run run, String input) {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        new ShopScreen(new Terminal(in, out, MESSAGES), MESSAGES, new Style(false), new Wording(MESSAGES)).open(run, events::add);
    }

    private String text() {
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
