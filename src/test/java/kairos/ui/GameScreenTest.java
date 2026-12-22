package kairos.ui;

import kairos.combat.Attribute;
import kairos.content.Armor;
import kairos.content.CharacterClass;
import kairos.content.Dungeon;
import kairos.content.Material;
import kairos.content.Tier;
import kairos.content.Weapon;
import kairos.content.WeaponFamily;
import kairos.game.Activity;
import kairos.game.Dice;
import kairos.game.Event;
import kairos.game.Expedition;
import kairos.game.Location;
import kairos.game.Lodging;
import kairos.game.Service;
import kairos.i18n.Language;
import kairos.i18n.Messages;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameScreenTest {

    private static final Messages MESSAGES = Messages.load(Language.PORTUGUESE);

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @Test
    void aFirstDayVisitsTheOpenPlacesAndEndsAtTheCamp() {
        play("1\n1\n1\n2\n1\n3\n1\n2\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("=== Dia 1 de 15 ==="));
        assertTrue(text.contains("Dia 1 de 15 | Guerreiro nível 1 (XP 0/50) | Vida 70/70 | Ouro 50 | Ações 3/3"));
        assertTrue(text.contains("1 - Ajudar Moradores (1 ação)"));
        assertTrue(text.contains("Você ajuda os moradores, que pagam pelo serviço."));
        assertTrue(text.contains("  +8 de ouro"));
        assertTrue(text.contains("Você treina no campo."));
        assertTrue(text.contains("  Nada a recuperar."));
        assertTrue(text.contains("O dia 1 terminou. Onde você passa a noite?"));
        assertTrue(text.contains("1 - Taverna do Poente: recupera toda a vida, 10 de ouro"));
        assertTrue(text.contains("2 - Acampamento: recupera 10% da vida, grátis"));
        assertTrue(text.contains("Você passa a noite no acampamento."));
        assertTrue(text.contains("=== Dia 2 de 15 ==="));
        assertTrue(text.contains("Guerreiro nível 1 (XP 8/50) | Vida 70/70 | Ouro 58 | Ações 3/3"));
    }

    @Test
    void advancedClassesAreComingSoonAndEveryPlaceIsOpen() {
        play("3\n1\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("Escolha a classe do personagem:\n1 - Guerreiro\n2 - Mago\n3 - Assassino [em breve]\n4 - Bruxo [em breve]\n0 - Voltar"));
        assertTrue(text.contains(MESSAGES.get("menu.unavailable")));
        assertTrue(text.contains("4 - Floresta das Hespérides\n"));
        assertTrue(text.contains("5 - Guilda dos Caçadores\n"));
        assertTrue(text.contains("6 - Masmorra\n"));
    }

    @Test
    void theDungeonOnlyOpensAtTheStartOfTheDay() {
        play("1\n2\n1\n6\n1\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("1 - Cripta de Geryon (nível recomendado 4) [só no início do dia]"));
        assertTrue(text.contains(MESSAGES.get("error.start-of-day") + "\n\nDia 1 de 15 | Guerreiro nível 1 (XP 5/50) | Vida 70/70 | Ouro 50 | Ações 2/3"));
    }

    @Test
    void theDungeonTakesTheWholeDayEvenAfterAnEscape() {
        play("1\n6\n1\n4\n2\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("Masmorra\n1 - Cripta de Geryon (nível recomendado 4)\n0 - Voltar"));
        assertTrue(text.contains("Você entra na Cripta de Geryon.\n\nEncontro 1 de 3\n\nEsqueleto aparece!"));
        assertTrue(text.contains("Você fugiu da luta.\n\nVocê sai da Cripta de Geryon.\n\nO dia 1 terminou. Onde você passa a noite?"));
        assertTrue(text.contains("=== Dia 2 de 15 ==="));
    }

    @Test
    void exploringTheForestCanEndInAFightAndItsRewards() {
        play("1\n4\n1\n" + "1\n".repeat(60), TestDice.lucky());
        String text = text();
        assertTrue(text.contains("1 - Explorar Floresta (2 ações)"));
        assertTrue(text.contains("Algo se mexe entre as árvores."));
        assertTrue(text.contains("Vitória!"));
        assertTrue(text.contains("  +10 de ouro"));
        assertTrue(text.contains("  2 couros: +12 de ouro"));
        assertTrue(text.contains("  +24 de XP"));
    }

    @Test
    void dyingEndsTheGame() {
        play("1\n4\n1\n" + "1\n".repeat(120), TestDice.script(0, 0, 0, 95));
        String text = text();
        assertTrue(text.contains("Derrota."));
        assertTrue(text.contains("=== Fim da partida ==="));
        assertTrue(text.contains("Você caiu no dia 1, no nível 1."));
        assertFalse(text.contains("O dia 1 terminou."));
    }

    @Test
    void theForestWaitsForTwoActions() {
        play("1\n" + "2\n1\n".repeat(2) + "4\n1\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("1 - Explorar Floresta (2 ações) [faltam ações]"));
        assertTrue(text.contains(MESSAGES.get("error.no-actions")));
    }

    @Test
    void levelingUpCanFollowTheClassGrowth() {
        play("1\n" + "2\n1\n".repeat(3) + "6\n1\n0\n1\n", TestDice.rolling(90));
        String text = text();
        assertTrue(text.contains("Treino excelente!"));
        assertTrue(text.contains("  Você chegou ao nível 2!"));
        assertTrue(text.contains("Você tem 3 pontos de atributo para distribuir."));
        assertTrue(text.contains("6 - Modelo da classe: +1 de Força, +2 de Vitalidade por nível"));
        assertTrue(text.contains("  Força sobe para 7."));
        assertTrue(text.contains("  Vitalidade sobe para 10."));
        assertTrue(text.contains("Guerreiro nível 2 (XP 10/70) | Vida 90/90 | Ouro 40 | Ações 3/3"));
    }

    @Test
    void pointsCanBeSpentOneByOne() {
        play("2\n" + "2\n1\n".repeat(3) + "2\n2\n2\n2\n0\n1\n", TestDice.rolling(90));
        String text = text();
        assertTrue(text.contains("2 - Magia: 9"));
        assertTrue(text.contains("Você tem 1 ponto de atributo para distribuir."));
        assertTrue(text.contains("  Magia sobe para 12."));
        assertTrue(text.contains("Dia 2 de 15 | Mago nível 2 (XP 10/70) | Vida 60/60 | Mana 60/60 | Ouro 50 | Ações 3/3"));
    }

    @Test
    void theClassGrowthWaitsForWholeLevels() {
        play("1\n" + "2\n1\n".repeat(3) + "1\n6\n3\n3\n2\n0\n1\n", TestDice.rolling(90));
        String text = text();
        assertTrue(text.contains("6 - Modelo da classe: +1 de Força, +2 de Vitalidade por nível [só com os pontos de níveis inteiros]"));
        assertTrue(text.contains(MESSAGES.get("error.whole-levels")));
        assertTrue(text.contains("  Vitalidade sobe para 10."));
    }

    @Test
    void endingTheDayEarlyAsksFirst() {
        play("1\n8\n0\n8\n1\n2\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("Ainda restam 3 ações. Encerrar o dia mesmo assim?"));
        assertTrue(text.contains("=== Dia 2 de 15 ==="));
    }

    @Test
    void theTavernIsRefusedWithoutGold() {
        play("1\n" + "8\n1\n1\n".repeat(5) + "8\n1\n1\n2\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("1 - Taverna do Poente: recupera toda a vida, 10 de ouro [sem ouro]"));
        assertTrue(text.contains(MESSAGES.get("error.no-gold")));
        assertTrue(text.contains("=== Dia 7 de 15 ==="));
    }

    @Test
    void magesSeeTheirManaWhenItIsRecovered() {
        play("2\n8\n1\n1\n0\n1\n", TestDice.lucky());
        assertTrue(text().contains("1 - Taverna do Poente: recupera toda a vida e a mana, 10 de ouro"));
    }

    @Test
    void theVillageShopTradesWithoutSpendingActions() {
        play("1\n1\n2\n1\n1\n2\n0\n2\n1\n1\n0\n0\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("1 - Ajudar Moradores (1 ação)\n2 - Loja\n0 - Voltar"));
        assertTrue(text.contains("Loja | Ouro 50"));
        assertTrue(text.contains("1 - Poção de Vida Pequena (recupera 30 de vida): 15 de ouro, restam 5"));
        assertTrue(text.contains("18 - Espada de Aço (+10 de ataque): 220 de ouro, resta 1 [nível 5]"));
        assertTrue(text.contains("20 - Cota de Malha (+5 de defesa): 80 de ouro, resta 1 [sem ouro]"));
        assertTrue(text.contains("Quantas unidades? De 1 a 3, ou 0 para voltar."));
        assertTrue(text.contains("Você compra Poção de Vida Pequena x2 por 30 de ouro."));
        assertTrue(text.contains("1 - Poção de Vida Pequena (recupera 30 de vida): 15 de ouro, restam 3"));
        assertTrue(text.contains("1 - Poção de Vida Pequena x4: 7 de ouro"));
        assertTrue(text.contains("Quantas unidades? De 1 a 4, ou 0 para voltar."));
        assertTrue(text.contains("Você vende Poção de Vida Pequena por 7 de ouro."));
        assertTrue(text.contains("Guerreiro nível 1 (XP 0/50) | Vida 70/70 | Ouro 27 | Ações 3/3"));
    }

    @Test
    void boughtGearCanBeEquippedRightAway() {
        play("1\n1\n1\n1\n2\n1\n17\n1\n0\n0\n7\n0\n0\n1\n", TestDice.rolling(95));
        String text = text();
        assertTrue(text.contains("Você compra Espada de Ferro por 90 de ouro."));
        assertTrue(text.contains("Equipar Espada de Ferro agora?"));
        assertTrue(text.contains("Você equipa Espada de Ferro."));
        assertTrue(text.contains("Equipado: Espada de Ferro (+6 de ataque) e Gibão de Couro (+2 de defesa)"));
        assertTrue(text.contains("Equipamentos guardados\n2 - Espada de Bronze x1: +3 de ataque"));
    }

    @Test
    void potionsWorkFromTheInventoryWhileTheyHelp() {
        play("1\n4\n1\n7\n1\n1\n0\n0\n1\n", TestDice.rolling(95));
        String text = text();
        assertTrue(text.contains("7 - Inventário"));
        assertTrue(text.contains("8 - Encerrar o dia"));
        assertTrue(text.contains("Vida 56/70 | Ouro 50"));
        assertTrue(text.contains("1 - Poção de Vida Pequena x2: recupera 30 de vida\n"));
        assertTrue(text.contains("Você usa Poção de Vida Pequena.\n  Recupera 14 de vida."));
        assertTrue(text.contains("1 - Poção de Vida Pequena x1: recupera 30 de vida [sem efeito]"));
        assertTrue(text.contains(MESSAGES.get("error.no-effect")));
    }

    @Test
    void battleItemsWaitForBattles() {
        play("1\n1\n1\n7\n2\n0\n0\n1\n", TestDice.rolling(65));
        String text = text();
        assertTrue(text.contains("2 - Antídoto x1: cura veneno [só em combate]"));
        assertTrue(text.contains(MESSAGES.get("error.battle-only")));
    }

    @Test
    void theDaysCountDownToTheDungeonOnTheLastOne() {
        play("1\n" + "8\n1\n2\n".repeat(14), TestDice.lucky());
        String text = text();
        String warning = MESSAGES.get("game.last-night");
        assertTrue(text.contains("O dia 14 terminou. Onde você passa a noite?\n" + warning + "\n"));
        assertEquals(text.indexOf(warning), text.lastIndexOf(warning));
        String lastDay = text.substring(text.indexOf("=== Dia 15 de 15 ==="));
        assertTrue(lastDay.startsWith("=== Dia 15 de 15 ===\n\n" + MESSAGES.get("game.last-day")
                + "\n\nVocê entra na Cripta de Geryon.\n\nEncontro 1 de 3\n"));
        assertFalse(lastDay.contains(MESSAGES.get("game.end-day")));
    }

    @Test
    void rumorsBecomeNotesInTheInventory() {
        play("1\n1\n1\n7\n0\n0\n1\n", TestDice.rolling(85));
        String text = text();
        String note = MESSAGES.get("note.boss-1.thunder");
        assertTrue(text.contains(MESSAGES.get("event.help-rumor") + "\n" + MESSAGES.get("game.note", note) + "\n  +3 de XP"));
        assertTrue(text.contains(MESSAGES.get("section.notes") + "\n" + MESSAGES.get("inventory.note", note) + "\n0 - Voltar"));
    }

    @Test
    void droppedGearGoesToTheInventory() {
        play("1\n4\n1\n" + "1\n".repeat(80), TestDice.script(0, 90, 0));
        assertTrue(text().contains("  Você encontra: Adaga de Ferro (vai para o inventário)."));
    }

    @Test
    void goingBackFromTheClassChoiceStartsNoGame() {
        play("0\n", TestDice.lucky());
        assertFalse(text().contains("=== Dia 1 de 15 ==="));
    }

    @Test
    void closingTheInputEndsTheGameQuietly() {
        assertDoesNotThrow(() -> play("1\n1\n", TestDice.lucky()), "input closed");
        assertTrue(text().contains("=== Dia 1 de 15 ==="));
    }

    @Test
    void everyPlaceActivityEventLodgingAndMaterialHasAName() {
        for (Location location : Location.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(location.nameKey()), location.name());
        }
        for (Activity activity : Activity.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(activity.nameKey()), activity.name());
            for (Event event : activity.events().events()) {
                assertDoesNotThrow(() -> MESSAGES.get(event.nameKey()), event.nameKey());
            }
        }
        for (Lodging lodging : Lodging.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(lodging.nameKey() + ".night"), lodging.name());
        }
        for (Attribute attribute : Attribute.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(attribute.nameKey()), attribute.name());
        }
        for (Material material : Material.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(material.nameKey(), 1), material.name());
        }
        for (CharacterClass characterClass : CharacterClass.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(characterClass.nameKey()), characterClass.name());
        }
        for (Service service : Service.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(service.nameKey()), service.name());
        }
        for (Dungeon dungeon : Dungeon.values()) {
            assertDoesNotThrow(() -> MESSAGES.get(dungeon.nameKey()), dungeon.name());
            assertDoesNotThrow(() -> MESSAGES.get(dungeon.boss().nameKey()), dungeon.name());
            for (String note : dungeon.notes()) {
                assertDoesNotThrow(() -> MESSAGES.get(note), note);
            }
        }
        for (Event event : Expedition.CHESTS.events()) {
            assertDoesNotThrow(() -> MESSAGES.get(event.nameKey()), event.nameKey());
        }
    }

    @Test
    void gearNamesFollowTheTier() {
        Wording wording = new Wording(MESSAGES);
        assertEquals("Espada de Ferro", wording.equipment(new Weapon(WeaponFamily.SWORD, Tier.AVERAGE)));
        assertEquals("Cajado de Adepto", wording.equipment(new Weapon(WeaponFamily.STAFF, Tier.AVERAGE)));
        assertEquals("Cajado de Arquimago", wording.equipment(new Weapon(WeaponFamily.STAFF, Tier.GREAT)));
        assertEquals("Maça de Adamante", wording.equipment(new Weapon(WeaponFamily.MACE, Tier.GREAT)));
        assertEquals("Lança de Aço", wording.equipment(new Weapon(WeaponFamily.SPEAR, Tier.GOOD)));
        assertEquals("Gibão de Couro", wording.equipment(new Armor(Tier.POOR)));
        Wording english = new Wording(Messages.load(Language.ENGLISH));
        assertEquals("Iron Sword", english.equipment(new Weapon(WeaponFamily.SWORD, Tier.AVERAGE)));
        assertEquals("Archmage Staff", english.equipment(new Weapon(WeaponFamily.STAFF, Tier.GREAT)));
        assertEquals("Adamant Cuirass", english.equipment(new Armor(Tier.GREAT)));
        assertEquals("+3 de magia, +1 de ataque", wording.bonus(new Weapon(WeaponFamily.STAFF, Tier.AVERAGE)));
        assertEquals("+4 de ataque, +10% de crítico", wording.bonus(new Weapon(WeaponFamily.DAGGER, Tier.AVERAGE)));
        assertEquals("+14 de defesa", wording.bonus(new Armor(Tier.GREAT)));
    }

    private void play(String input, Dice dice) {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        new GameScreen(new Terminal(in, out, MESSAGES), MESSAGES, new Style(false), dice).play();
    }

    private String text() {
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
