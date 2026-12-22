package kairos.ui;

import kairos.combat.Action;
import kairos.combat.BattleLog;
import kairos.combat.Tactic;
import kairos.content.CharacterClass;
import kairos.content.Dungeon;
import kairos.game.GameEvent;
import kairos.game.GameLog;
import kairos.game.Hero;
import kairos.game.Lodging;
import kairos.game.Run;
import kairos.i18n.Language;
import kairos.i18n.Messages;
import kairos.support.Heroes;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DungeonScreenTest {

    private static final Messages MESSAGES = Messages.load(Language.PORTUGUESE);
    private static final Tactic ATTACK = (actor, own, foes) -> new Action.Attack(foes.living().getFirst());
    private static final Tactic FIRE = (actor, own, foes) -> new Action.UseSkill(actor.profile().skills().getFirst(), foes.living().getFirst());
    private static final Tactic FLEE = (actor, own, foes) -> new Action.Flee();

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final List<GameEvent> events = new ArrayList<>();

    @Test
    void leavingBetweenEncountersAsksFirstAndEndsTheVisit() {
        Run run = run(Heroes.champion(), ATTACK);
        explore(run, "0\n0\n0\n1\n");
        String text = text();
        assertTrue(text.contains("Você entra na Cripta de Geryon.\n\nEncontro 1 de 3\n"));
        assertTrue(text.contains("Dia 1 de 15 | Guerreiro nível 8 (XP 22/190) | Vida 210/210 | Ouro 86 | Encontros vencidos 1/3\n"
                + "1 - Seguir para o encontro 2\n2 - Inventário\n0 - Sair da masmorra\n"));
        assertEquals(2, count(text, "Sair agora encerra o dia sem a luta contra o chefe. Sair mesmo assim?"));
        assertTrue(text.endsWith("Você sai da Cripta de Geryon.\n"));
        assertFalse(text.contains("Encontro 2 de 3"));
        assertEquals(0, run.actionsLeft());
        assertFalse(run.over());
    }

    @Test
    void theBossRoomFollowsTheThirdEncounterAndBeatingTheBossEndsTheGame() {
        Run run = run(Heroes.champion(), ATTACK);
        explore(run, "1\n1\n1\n");
        String text = text();
        assertTrue(text.contains("Encontro 3 de 3"));
        assertTrue(text.contains("Encontros vencidos 3/3\n1 - Seguir para o chefe\n"));
        assertTrue(text.contains("\nSala do chefe\n"));
        assertTrue(text.endsWith("=== Você venceu! ===\nVocê derrotou Orthros no dia 1, no nível 9.\n"
                + "Por enquanto, a aventura termina aqui. Obrigado por jogar!\n"));
        assertFalse(text.contains("Você sai da Cripta de Geryon."));
        assertTrue(run.won());
    }

    @Test
    void theInventoryIsAtHandBetweenEncounters() {
        Run run = run(Heroes.champion(), ATTACK);
        explore(run, "2\n0\n0\n1\n");
        String text = text();
        assertTrue(text.contains("Equipado: Espada de Adamante (+15 de ataque) e Couraça de Adamante (+14 de defesa)"));
        assertEquals(2, count(text, "0 - Sair da masmorra"));
        assertTrue(text.endsWith("Você sai da Cripta de Geryon.\n"));
    }

    @Test
    void pointsFromALevelUpAreSpentBeforeGoingOn() {
        Hero hero = Heroes.champion();
        hero.gainExperience(hero.experienceToNextLevel() - 10);
        explore(run(hero, ATTACK), "6\n0\n1\n");
        String text = text();
        assertTrue(text.contains("Você tem 3 pontos de atributo para distribuir."));
        assertTrue(text.contains("Guerreiro nível 9 (XP 12/210)"));
    }

    @Test
    void magesSeeTheirManaBetweenEncounters() {
        explore(run(Hero.start(CharacterClass.MAGE), FIRE), "0\n1\n");
        assertTrue(text().contains("Dia 1 de 15 | Mago nível 1 (XP 22/50) | Vida 22/50 | Mana 30/46 | Ouro 86 | Encontros vencidos 1/3"));
    }

    @Test
    void theLastDayOffersNoWayOut() {
        Run run = run(Heroes.champion(), ATTACK);
        toLastDay(run);
        explore(run, "1\n1\n1\n");
        String text = text();
        assertTrue(text.contains("Encontros vencidos 1/3\n1 - Seguir para o encontro 2\n2 - Inventário\n"));
        assertFalse(text.contains("Sair da masmorra"));
        assertTrue(run.won());
    }

    @Test
    void fleeingOnTheLastDayEndsTheGameWithTheBossStanding() {
        Run run = run(Hero.start(CharacterClass.WARRIOR), FLEE);
        toLastDay(run);
        explore(run, "");
        assertTrue(text().endsWith("\n" + MESSAGES.get("game.time-up-title") + "\n"
                + MESSAGES.get("game.time-up", "Orthros", 15, 1) + "\n"));
        assertTrue(run.timeUp());
    }

    @Test
    void fallingInTheDungeonLeavesTheEndToTheGameScreen() {
        Hero hero = Hero.start(CharacterClass.WARRIOR);
        hero.lose(100);
        Run run = run(hero, ATTACK);
        explore(run, "");
        String text = text();
        assertTrue(text.endsWith("Encontro 1 de 3\n"));
        assertTrue(run.over());
        assertEquals(new GameEvent.Died(1, 1), events.getLast());
    }

    private static void toLastDay(Run run) {
        while (!run.onLastDay()) {
            run.spendNight(Lodging.CAMP, GameLog.silent());
        }
    }

    private Run run(Hero hero, Tactic tactic) {
        return new Run(hero, TestDice.lucky(), tactic, BattleLog.silent());
    }

    private void explore(Run run, String input) {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
        Terminal terminal = new Terminal(in, out, MESSAGES);
        Style style = new Style(false);
        LevelUpScreen levelUp = new LevelUpScreen(terminal, MESSAGES, style);
        InventoryScreen inventory = new InventoryScreen(terminal, MESSAGES, style, new Wording(MESSAGES));
        new DungeonScreen(terminal, MESSAGES, style, inventory, levelUp).explore(run, Dungeon.DUNGEON_1, events::add);
    }

    private String text() {
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static int count(String text, String fragment) {
        return text.split(Pattern.quote(fragment), -1).length - 1;
    }
}
