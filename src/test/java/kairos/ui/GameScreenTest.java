package kairos.ui;

import kairos.combat.Attribute;
import kairos.content.CharacterClass;
import kairos.content.Material;
import kairos.game.Activity;
import kairos.game.Dice;
import kairos.game.Event;
import kairos.game.Location;
import kairos.game.Lodging;
import kairos.i18n.Messages;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameScreenTest {

    private static final Messages MESSAGES = Messages.load(Locale.forLanguageTag("pt-BR"));

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @Test
    void aFirstDayVisitsTheOpenPlacesAndEndsAtTheCamp() {
        play("1\n1\n1\n2\n1\n3\n1\n2\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("=== Dia 1 ==="));
        assertTrue(text.contains("Guerreiro nível 1 (XP 0/50) | Vida 70/70 | Ouro 50 | Ações 3/3"));
        assertTrue(text.contains("1 - Ajudar Moradores (1 ação)"));
        assertTrue(text.contains("Você ajuda os moradores, que pagam pelo serviço."));
        assertTrue(text.contains("  +8 de ouro"));
        assertTrue(text.contains("Você treina no campo."));
        assertTrue(text.contains("  Nada a recuperar."));
        assertTrue(text.contains("O dia 1 terminou. Onde você passa a noite?"));
        assertTrue(text.contains("1 - Taverna: recupera toda a vida, 10 de ouro"));
        assertTrue(text.contains("2 - Acampamento: recupera 40% da vida, grátis"));
        assertTrue(text.contains("Você passa a noite no acampamento."));
        assertTrue(text.contains("=== Dia 2 ==="));
        assertTrue(text.contains("Guerreiro nível 1 (XP 8/50) | Vida 70/70 | Ouro 58 | Ações 3/3"));
    }

    @Test
    void placesWithoutActivitiesAndAdvancedClassesAreComingSoon() {
        play("3\n1\n6\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("3 - Assassino [em breve]"));
        assertTrue(text.contains("4 - Floresta\n"));
        assertTrue(text.contains("5 - Guilda\n"));
        assertTrue(text.contains("6 - Masmorra [em breve]"));
        assertTrue(text.contains(MESSAGES.get("menu.unavailable")));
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
        assertTrue(text.contains("Guerreiro nível 2 (XP 10/100) | Vida 90/90 | Ouro 40 | Ações 3/3"));
    }

    @Test
    void pointsCanBeSpentOneByOne() {
        play("2\n" + "2\n1\n".repeat(3) + "2\n2\n2\n2\n0\n1\n", TestDice.rolling(90));
        String text = text();
        assertTrue(text.contains("2 - Magia: 9"));
        assertTrue(text.contains("Você tem 1 ponto de atributo para distribuir."));
        assertTrue(text.contains("  Magia sobe para 12."));
        assertTrue(text.contains("Mago nível 2 (XP 10/100) | Vida 60/60 | Mana 60/60 | Ouro 50 | Ações 3/3"));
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
        play("1\n7\n0\n7\n1\n2\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("Ainda restam 3 ações. Encerrar o dia mesmo assim?"));
        assertTrue(text.contains("=== Dia 2 ==="));
    }

    @Test
    void theTavernIsRefusedWithoutGold() {
        play("1\n" + "7\n1\n1\n".repeat(5) + "7\n1\n1\n2\n0\n1\n", TestDice.lucky());
        String text = text();
        assertTrue(text.contains("1 - Taverna: recupera toda a vida, 10 de ouro [sem ouro]"));
        assertTrue(text.contains(MESSAGES.get("error.no-gold")));
        assertTrue(text.contains("=== Dia 7 ==="));
    }

    @Test
    void magesSeeTheirManaWhenItIsRecovered() {
        play("2\n7\n1\n1\n0\n1\n", TestDice.lucky());
        assertTrue(text().contains("1 - Taverna: recupera toda a vida e a mana, 10 de ouro"));
    }

    @Test
    void goingBackFromTheClassChoiceStartsNoGame() {
        play("0\n", TestDice.lucky());
        assertFalse(text().contains("=== Dia 1 ==="));
    }

    @Test
    void closingTheInputEndsTheGameQuietly() {
        assertDoesNotThrow(() -> play("1\n1\n", TestDice.lucky()), "input closed");
        assertTrue(text().contains("=== Dia 1 ==="));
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
            assertDoesNotThrow(() -> MESSAGES.get(characterClass.nameKey() + ".description"), characterClass.name());
        }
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
