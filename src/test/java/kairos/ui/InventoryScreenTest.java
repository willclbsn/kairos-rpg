package kairos.ui;

import kairos.combat.Action;
import kairos.combat.BattleLog;
import kairos.combat.Tactic;
import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.content.WeaponFamily;
import kairos.game.GameEvent;
import kairos.game.Hero;
import kairos.game.Run;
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

class InventoryScreenTest {

    private static final Messages MESSAGES = Messages.load(Language.PORTUGUESE);
    private static final Tactic ATTACK = (actor, own, foes) -> new Action.Attack(foes.living().getFirst());

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final List<GameEvent> events = new ArrayList<>();

    @Test
    void equippingSwapsTheGearInUse() {
        Run run = run(CharacterClass.WARRIOR);
        run.hero().store(new Armor(Tier.AVERAGE));
        open(run, "2\n0\n");
        String text = text();
        assertTrue(text.contains("Equipado: Espada de Bronze (+3 de ataque) e Gibão de Couro (+2 de defesa)"));
        assertTrue(text.contains("Equipamentos guardados\n2 - Cota de Malha x1: +5 de defesa"));
        assertTrue(text.contains("Equipado: Espada de Bronze (+3 de ataque) e Cota de Malha (+5 de defesa)"));
        assertTrue(text.contains("2 - Gibão de Couro x1: +2 de defesa"));
        assertEquals(List.of(new GameEvent.Equipped(new Armor(Tier.AVERAGE))), events);
    }

    @Test
    void weaponsOfOtherClassesStayStored() {
        Run run = run(CharacterClass.WARRIOR);
        Weapon dagger = new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE);
        run.hero().store(dagger);
        run.hero().store(dagger);
        open(run, "2\n0\n");
        String text = text();
        assertTrue(text.contains("2 - Adaga de Ferro x2: +4 de ataque, +10% de crítico [outra classe]"));
        assertTrue(text.contains(MESSAGES.get("error.wrong-weapon")));
        assertEquals(List.of(), events);
    }

    @Test
    void magesSeeTheirManaAndStaff() {
        open(run(CharacterClass.MAGE), "0\n");
        String text = text();
        assertTrue(text.contains("Vida 50/50 | Mana 46/46 | Ouro 50"));
        assertTrue(text.contains("Equipado: Cajado de Aprendiz (+1 de magia, +1 de ataque) e Gibão de Couro (+2 de defesa)"));
    }

    @Test
    void notesAreThereToBeRead() {
        Run run = run(CharacterClass.WARRIOR);
        run.hero().takeNote("note.boss-1.thunder");
        run.hero().takeNote("note.boss-1.twice");
        open(run, "0\n");
        assertTrue(text().contains(MESSAGES.get("section.notes") + "\n"
                + MESSAGES.get("inventory.note", MESSAGES.get("note.boss-1.thunder")) + "\n"
                + MESSAGES.get("inventory.note", MESSAGES.get("note.boss-1.twice")) + "\n0 - Voltar"));
    }

    @Test
    void anEmptyInventorySaysSo() {
        Run run = run(CharacterClass.WARRIOR);
        Hero hero = run.hero();
        hero.bag().take(ItemType.SMALL_HEALTH_POTION.item());
        hero.bag().take(ItemType.SMALL_HEALTH_POTION.item());
        open(run, "0\n");
        assertTrue(text().contains(MESSAGES.get("inventory.empty")));
    }

    private Run run(CharacterClass characterClass) {
        return new Run(Hero.start(characterClass), TestDice.lucky(), ATTACK, BattleLog.silent());
    }

    private void open(Run run, String input) {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        new InventoryScreen(new Terminal(in, out, MESSAGES), MESSAGES, new Style(false), new Wording(MESSAGES)).open(run, events::add);
    }

    private String text() {
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
