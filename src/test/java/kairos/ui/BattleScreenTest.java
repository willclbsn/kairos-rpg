package kairos.ui;

import kairos.combat.Action;
import kairos.combat.Affinities;
import kairos.combat.Affinity;
import kairos.combat.Bag;
import kairos.combat.BattleEvent;
import kairos.combat.Combatant;
import kairos.combat.Condition;
import kairos.combat.DamageType;
import kairos.combat.Item;
import kairos.combat.ItemEffect;
import kairos.combat.Reach;
import kairos.combat.Resolver;
import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.combat.SkillEffect;
import kairos.combat.Stance;
import kairos.combat.Stat;
import kairos.content.CharacterClass;
import kairos.content.EnemyType;
import kairos.content.HeroBuild;
import kairos.content.ItemType;
import kairos.content.Tier;
import kairos.i18n.Messages;
import kairos.support.Fighters;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
        int index = mage.profile().skills().stream().map(Skill::nameKey).toList().indexOf("skill.mage-7") + 1;
        Action action = screen("2\n" + index + "\n").choose(mage, party(mage, Bag.empty()), EnemyType.GOBLIN.group(3, null));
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

    @Test
    void selfSkillNeedsNoTarget() {
        Skill guard = new Skill("skill.warrior-2", Resource.TP, 30, DamageType.PHYSICAL, Reach.SELF, 0, new SkillEffect.Ready(Stance.GUARD));
        Combatant warrior = new Combatant(Fighters.profile("class.warrior", 100, 0, 0, Resource.TP, 0, Affinities.none(), List.of(guard)));
        warrior.gainTp(30);
        Action action = screen("2\n1\n").choose(warrior, party(warrior, Bag.empty()), EnemyType.WOLF.group(3, null));
        assertSame(warrior, assertInstanceOf(Action.UseSkill.class, action).target());
        assertTrue(text().contains("1 - Habilidade 2: metade do dano até o próximo turno, em você, 30 TP"));
    }

    @Test
    void silenceBlocksSpells() {
        Combatant mage = hero(CharacterClass.MAGE, 1);
        mage.afflict(Condition.SILENCE);
        Action action = screen("2\n1\n1\n").choose(mage, party(mage, Bag.empty()), EnemyType.BOAR.group(1, null));
        assertInstanceOf(Action.Attack.class, action);
        assertTrue(text().contains("[em silêncio]"));
        assertTrue(text().contains("Em silêncio, não dá para usar magias."));
    }

    @Test
    void cureIsRefusedWithoutTheCondition() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Item antidote = new Item("item.antidote", new ItemEffect.Cure(Set.of(Condition.POISON)));
        Action action = screen("3\n1\n1\n").choose(warrior, party(warrior, Bag.empty().add(antidote, 1)), EnemyType.BOAR.group(1, null));
        assertInstanceOf(Action.Attack.class, action);
        assertTrue(text().contains("Antídoto x1: cura veneno [sem efeito]"));
        assertTrue(text().contains("Esse item não tem efeito para você."));
    }

    @Test
    void statusShowsLevelsConditionAndStances() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Side boar = EnemyType.BOAR.group(1, null);
        warrior.shift(Stat.ATTACK, 1);
        warrior.afflict(Condition.POISON);
        warrior.assume(Stance.GUARD);
        boar.living().getFirst().shift(Stat.AGILITY, -2);
        screen("1\n").choose(warrior, party(warrior, Bag.empty()), boar);
        assertTrue(text().contains("[ataque +1, veneno (3), em guarda]"));
        assertTrue(text().contains("[agilidade -2]"));
    }

    @Test
    void levelsAndConditionsAreNarrated() {
        Combatant warrior = hero(CharacterClass.WARRIOR, 1);
        Side heroes = party(warrior, Bag.empty());
        Side boar = EnemyType.BOAR.group(1, null);
        Combatant foe = boar.living().getFirst();
        BattleScreen screen = screen("");
        screen.record(new BattleEvent.Started(heroes, boar));
        screen.record(new BattleEvent.TurnsLeft(heroes, 1, 0));
        screen.record(new BattleEvent.ActionLost(warrior, Condition.SLEEP));
        screen.record(new BattleEvent.LevelChanged(foe, Stat.AGILITY, -1));
        screen.record(new BattleEvent.LevelExpired(foe, Stat.AGILITY));
        screen.record(new BattleEvent.Afflicted(warrior, Condition.POISON));
        screen.record(new BattleEvent.PoisonDamage(warrior, 10));
        screen.record(new BattleEvent.Recovered(warrior, Condition.POISON));
        screen.record(new BattleEvent.Resisted(foe, Condition.SLEEP));
        screen.record(new BattleEvent.Readied(warrior, Stance.COUNTER));
        screen.record(new BattleEvent.Countered(warrior, foe));
        String text = text();
        assertTrue(text.contains("[X] Guerreiro está dormindo e perde a vez."));
        assertTrue(text.contains("Javali fica com agilidade -1."));
        assertTrue(text.contains("Javali fica com agilidade normal de novo."));
        assertTrue(text.contains("O veneno atinge Guerreiro."));
        assertTrue(text.contains("O veneno tira 10 de vida de Guerreiro."));
        assertTrue(text.contains("O veneno de Guerreiro passa."));
        assertTrue(text.contains("Javali escapa do efeito."));
        assertTrue(text.contains("Guerreiro se prepara para revidar."));
        assertTrue(text.contains("Guerreiro revida!"));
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
