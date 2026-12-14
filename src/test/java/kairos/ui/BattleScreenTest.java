package kairos.ui;

import kairos.combat.Action;
import kairos.combat.Affinity;
import kairos.combat.Bag;
import kairos.combat.BattleEvent;
import kairos.combat.Combatant;
import kairos.combat.Resolver;
import kairos.combat.Side;
import kairos.content.CharacterClass;
import kairos.content.EnemyType;
import kairos.content.HeroBuild;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.i18n.Messages;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BattleScreenTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @Test
    void attackingASingleFoeNeedsNoTargetChoice() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Side boar = EnemyType.BOAR.group(1, null);
        Action action = screen("1\n").choose(warrior, party(warrior, Bag.empty()), boar);
        assertSame(boar.living().getFirst(), assertInstanceOf(Action.Attack.class, action).target());
    }

    @Test
    void attackingAPackAsksForTheTarget() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Side wolves = EnemyType.WOLF.group(3, null);
        Action action = screen("1\n2\n").choose(warrior, party(warrior, Bag.empty()), wolves);
        assertSame(wolves.living().get(1), assertInstanceOf(Action.Attack.class, action).target());
    }

    @Test
    void escapingFromABossIsRefused() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Action action = screen("4\n1\n").choose(warrior, party(warrior, Bag.empty()), EnemyType.BOSS_1.group(1, null));
        assertInstanceOf(Action.Attack.class, action);
        assertTrue(text().contains("Não dá para fugir de um chefe."));
    }

    @Test
    void skillWithoutEnoughTpIsRefused() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Action action = screen("2\n1\n1\n").choose(warrior, party(warrior, Bag.empty()), EnemyType.BOAR.group(1, null));
        assertInstanceOf(Action.Attack.class, action);
        assertTrue(text().contains("TP insuficiente."));
    }

    @Test
    void areaSpellNeedsNoTarget() {
        Combatant mage = hero(CharacterClass.MAGE, 4);
        Action action = screen("2\n6\n").choose(mage, party(mage, Bag.empty()), EnemyType.GOBLIN.group(3, null));
        assertEquals("skill.mage-7", assertInstanceOf(Action.UseSkill.class, action).skill().nameKey());
    }

    @Test
    void goingBackReturnsToTheMainMenu() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Action action = screen("2\n0\n1\n").choose(warrior, party(warrior, Bag.empty()), EnemyType.BOAR.group(1, null));
        assertInstanceOf(Action.Attack.class, action);
    }

    @Test
    void manaPotionIsRefusedToClassesWithoutMana() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Bag bag = Bag.empty().add(ItemType.SMALL_MANA_POTION.item(), 1);
        Action action = screen("3\n1\n1\n").choose(warrior, party(warrior, bag), EnemyType.BOAR.group(1, null));
        assertInstanceOf(Action.Attack.class, action);
        assertTrue(text().contains("Esse item não tem efeito para você."));
    }

    @Test
    void closedInputStopsTheChoice() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        BattleScreen screen = screen("");
        assertThrows(InputClosedException.class,
                () -> screen.choose(warrior, party(warrior, Bag.empty()), EnemyType.BOAR.group(1, null)));
    }

    @Test
    void repeatedEnemiesGetLettersAndActionsShowTheirTurns() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Side heroes = party(warrior, Bag.empty());
        Side wolves = EnemyType.WOLF.group(2, null);
        Combatant first = wolves.living().getFirst();
        BattleScreen screen = screen("");
        screen.record(new BattleEvent.Started(heroes, wolves));
        screen.record(new BattleEvent.TurnsLeft(heroes, 1, 1));
        screen.record(new BattleEvent.Acted(warrior, new Action.Attack(first)));
        screen.record(new BattleEvent.Damaged(first, 7, false, Affinity.WEAK));
        String text = text();
        assertTrue(text.contains("Lobo A e Lobo B aparecem!"));
        assertTrue(text.contains("[X][~] Guerreiro ataca Lobo A."));
        assertTrue(text.contains("Lobo A sofre 7 de dano. Fraqueza!"));
    }

    private BattleScreen screen(String input) {
        Messages messages = Messages.load(Locale.forLanguageTag("pt-BR"));
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        Terminal terminal = new Terminal(in, out, messages);
        return new BattleScreen(terminal, messages, new Style(false), new Resolver(TestDice.steady()));
    }

    private String text() {
        return output.toString(StandardCharsets.UTF_8);
    }

    private static Combatant hero(CharacterClass characterClass, int level) {
        return new Combatant(new HeroBuild(characterClass, level, Tier.POOR, Tier.POOR).profile());
    }

    private static Side party(Combatant hero, Bag bag) {
        return Side.heroes(List.of(hero), bag, null);
    }
}
