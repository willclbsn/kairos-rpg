package kairos.combat;

import kairos.content.ItemType;
import kairos.support.Fighters;
import kairos.support.TestDice;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ResolverTest {

    private static final Skill FIRE = new Skill("skill.mage-1", Resource.MANA, 4, DamageType.FIRE, Reach.ONE, 14);
    private static final Skill FIRE_ON_ALL = new Skill("skill.mage-6", Resource.MANA, 10, DamageType.FIRE, Reach.ALL, 10);

    private final List<BattleEvent> events = new ArrayList<>();
    private final Resolver resolver = new Resolver(TestDice.steady());

    @Test
    void basicAttackGivesTpOnlyToTechniqueUsers() {
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        Combatant mage = new Combatant(Fighters.fighter(Resource.MANA, 40));
        Combatant target = new Combatant(Fighters.target(1000));
        Side foes = Fighters.enemies(null, target);
        resolver.resolve(new Action.Attack(target), warrior, Fighters.heroes(null, warrior), foes, events::add);
        resolver.resolve(new Action.Attack(target), mage, Fighters.heroes(null, mage), foes, events::add);
        assertEquals(15, warrior.tp());
        assertEquals(0, mage.tp());
    }

    @Test
    void tpStopsAtOneHundred() {
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        Combatant target = new Combatant(Fighters.target(1000));
        Side own = Fighters.heroes(null, warrior);
        Side foes = Fighters.enemies(null, target);
        for (int i = 0; i < 7; i++) {
            resolver.resolve(new Action.Attack(target), warrior, own, foes, events::add);
        }
        assertEquals(100, warrior.tp());
    }

    @Test
    void skillSpendsItsCost() {
        Combatant mage = new Combatant(Fighters.caster(FIRE));
        Combatant target = new Combatant(Fighters.target(100));
        resolver.resolve(new Action.UseSkill(FIRE, target), mage, Fighters.heroes(null, mage), Fighters.enemies(null, target), events::add);
        assertEquals(36, mage.mana());
        assertEquals(86, target.hp());
    }

    @Test
    void skillWithoutEnoughResourceIsRejected() {
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        Combatant target = new Combatant(Fighters.target(100));
        Skill technique = new Skill("skill.warrior-1", Resource.TP, 40, DamageType.PHYSICAL, Reach.ONE, 25);
        assertThrows(IllegalStateException.class, () -> resolver.resolve(new Action.UseSkill(technique, target), warrior,
                Fighters.heroes(null, warrior), Fighters.enemies(null, target), events::add));
        assertEquals(100, target.hp());
    }

    @Test
    void areaSkillHitsEveryLivingFoe() {
        Combatant mage = new Combatant(Fighters.caster(FIRE_ON_ALL));
        Combatant first = new Combatant(Fighters.target(100));
        Combatant second = new Combatant(Fighters.target(100));
        Combatant fallen = new Combatant(Fighters.target(100));
        fallen.takeDamage(100);
        Side foes = Fighters.enemies(null, first, second, fallen);
        resolver.resolve(new Action.UseSkill(FIRE_ON_ALL, first), mage, Fighters.heroes(null, mage), foes, events::add);
        assertEquals(90, first.hp());
        assertEquals(90, second.hp());
        assertEquals(2, events.stream().filter(event -> event instanceof BattleEvent.Damaged).count());
    }

    @Test
    void areaSkillKeepsTheWorstResult() {
        Affinities weak = Fighters.against(Affinity.WEAK, DamageType.FIRE);
        Combatant mage = new Combatant(Fighters.caster(FIRE_ON_ALL));
        Side allWeak = Fighters.enemies(null, new Combatant(Fighters.target(100, weak)), new Combatant(Fighters.target(100, weak)));
        Outcome extra = resolver.resolve(new Action.UseSkill(FIRE_ON_ALL, allWeak.living().getFirst()), mage,
                Fighters.heroes(null, mage), allWeak, events::add);
        Side oneImmune = Fighters.enemies(null, new Combatant(Fighters.target(100, weak)),
                new Combatant(Fighters.target(100, Fighters.against(Affinity.IMMUNE, DamageType.FIRE))));
        Outcome nullified = resolver.resolve(new Action.UseSkill(FIRE_ON_ALL, oneImmune.living().getFirst()), mage,
                Fighters.heroes(null, mage), oneImmune, events::add);
        assertEquals(Outcome.EXTRA, extra);
        assertEquals(Outcome.NULLIFIED, nullified);
    }

    @Test
    void healingPotionRestoresHealthUpToTheMaximum() {
        Item potion = ItemType.SMALL_HEALTH_POTION.item();
        Combatant hero = new Combatant(Fighters.fighter());
        hero.takeDamage(20);
        Side own = Side.heroes(List.of(hero), Bag.empty().add(potion, 1), null);
        Outcome outcome = resolver.resolve(new Action.UseItem(potion, hero), hero, own, Fighters.enemies(null, new Combatant(Fighters.target(10))), events::add);
        assertEquals(Outcome.NORMAL, outcome);
        assertEquals(100, hero.hp());
        assertEquals(20, assertInstanceOf(BattleEvent.Healed.class, events.getFirst()).amount());
        assertEquals(0, own.bag().count(potion));
    }

    @Test
    void manaPotionRestoresMana() {
        Item potion = ItemType.SMALL_MANA_POTION.item();
        Combatant mage = new Combatant(Fighters.caster(FIRE));
        Combatant target = new Combatant(Fighters.target(1000));
        Side own = Side.heroes(List.of(mage), Bag.empty().add(potion, 1), null);
        Side foes = Fighters.enemies(null, target);
        for (int i = 0; i < 5; i++) {
            resolver.resolve(new Action.UseSkill(FIRE, target), mage, own, foes, events::add);
        }
        resolver.resolve(new Action.UseItem(potion, mage), mage, own, foes, events::add);
        assertEquals(35, mage.mana());
    }

    @Test
    void stoneUsesTheBagAndHitsTheWeakness() {
        Item stone = ItemType.SMALL_FIRE_STONE.item();
        Combatant hero = new Combatant(Fighters.fighter());
        Combatant target = new Combatant(Fighters.target(100, Fighters.against(Affinity.WEAK, DamageType.FIRE)));
        Side own = Side.heroes(List.of(hero), Bag.empty().add(stone, 2), null);
        Outcome outcome = resolver.resolve(new Action.UseItem(stone, target), hero, own, Fighters.enemies(null, target), events::add);
        assertEquals(Outcome.EXTRA, outcome);
        assertEquals(55, target.hp());
        assertEquals(1, own.bag().count(stone));
    }

    @Test
    void itemMissingFromTheBagIsRejected() {
        Combatant hero = new Combatant(Fighters.fighter());
        Item potion = ItemType.SMALL_HEALTH_POTION.item();
        assertThrows(IllegalStateException.class, () -> resolver.resolve(new Action.UseItem(potion, hero), hero,
                Fighters.heroes(null, hero), Fighters.enemies(null, new Combatant(Fighters.target(10))), events::add));
    }

    @Test
    void escapeChanceDependsOnTheFastestFoe() {
        Side foes = Fighters.enemies(null, new Combatant(Fighters.agile(7)), new Combatant(Fighters.agile(2)));
        assertEquals(53, resolver.escapeChance(new Combatant(Fighters.agile(8)), foes));
        assertEquals(41, resolver.escapeChance(new Combatant(Fighters.agile(4)), foes));
    }

    @Test
    void escapeChanceStaysBetweenFiveAndNinetyFivePercent() {
        Side foes = Fighters.enemies(null, new Combatant(Fighters.agile(20)));
        assertEquals(95, resolver.escapeChance(new Combatant(Fighters.agile(60)), foes));
        assertEquals(5, resolver.escapeChance(new Combatant(Fighters.agile(0)), foes));
    }

    @Test
    void escapeIsImpossibleAgainstBosses() {
        Combatant hero = new Combatant(Fighters.agile(60));
        Side boss = Fighters.boss(null, new Combatant(Fighters.agile(0)));
        assertEquals(0, resolver.escapeChance(hero, boss));
        Outcome outcome = new Resolver(TestDice.lucky()).resolve(new Action.Flee(), hero, Fighters.heroes(null, hero), boss, events::add);
        assertEquals(Outcome.ESCAPE_FAILED, outcome);
    }

    @Test
    void escapeSucceedsOrFailsByChance() {
        Combatant hero = new Combatant(Fighters.agile(5));
        Side own = Fighters.heroes(null, hero);
        Side foes = Fighters.enemies(null, new Combatant(Fighters.agile(5)));
        assertEquals(Outcome.ESCAPED, new Resolver(TestDice.lucky()).resolve(new Action.Flee(), hero, own, foes, events::add));
        assertEquals(Outcome.ESCAPE_FAILED, new Resolver(TestDice.unlucky()).resolve(new Action.Flee(), hero, own, foes, events::add));
    }

    @Test
    void selfShiftRaisesTheUsersOwnLevel() {
        Combatant hero = new Combatant(Fighters.fighter());
        Skill rally = Fighters.effect("skill.warrior-3", Reach.SELF, new SkillEffect.Shift(Stat.ATTACK, 1));
        Outcome outcome = resolver.resolve(new Action.UseSkill(rally, hero), hero, Fighters.heroes(null, hero),
                Fighters.enemies(null, new Combatant(Fighters.target(10))), events::add);
        assertEquals(Outcome.NORMAL, outcome);
        assertEquals(1, hero.level(Stat.ATTACK));
        assertEquals(new BattleEvent.LevelChanged(hero, Stat.ATTACK, 1), events.getFirst());
    }

    @Test
    void debuffLowersTheTargetsLevel() {
        Combatant bandit = new Combatant(Fighters.target(30));
        Combatant hero = new Combatant(Fighters.fighter());
        Skill slow = Fighters.effect("skill.bandit-1", Reach.ONE, new SkillEffect.Shift(Stat.AGILITY, -1));
        resolver.resolve(new Action.UseSkill(slow, hero), bandit, Fighters.enemies(null, bandit), Fighters.heroes(null, hero), events::add);
        assertEquals(-1, hero.level(Stat.AGILITY));
    }

    @Test
    void conditionLandsWhenTheChanceHits() {
        Combatant fungus = new Combatant(Fighters.target(22));
        Combatant hero = new Combatant(Fighters.fighter());
        Outcome outcome = inflict(new Resolver(TestDice.lucky()), fungus, hero, Condition.POISON, 40);
        assertEquals(Outcome.NORMAL, outcome);
        assertTrue(hero.has(Condition.POISON));
        assertEquals(new BattleEvent.Afflicted(hero, Condition.POISON), events.getFirst());
    }

    @Test
    void failedConditionOnlySpendsTheAction() {
        Combatant fungus = new Combatant(Fighters.target(22));
        Combatant hero = new Combatant(Fighters.fighter());
        Outcome outcome = inflict(new Resolver(TestDice.unlucky()), fungus, hero, Condition.POISON, 40);
        assertEquals(Outcome.NORMAL, outcome);
        assertFalse(hero.has(Condition.POISON));
        assertEquals(new BattleEvent.Resisted(hero, Condition.POISON), events.getFirst());
    }

    @Test
    void immuneTargetsNullifyTheConditionAndEndTheTurn() {
        Combatant specter = new Combatant(Fighters.target(38));
        Combatant rock = new Combatant(Fighters.target(60, Affinities.none().immuneTo(Condition.SLEEP)));
        Outcome outcome = inflict(new Resolver(TestDice.lucky()), specter, rock, Condition.SLEEP, 30);
        assertEquals(Outcome.NULLIFIED, outcome);
        assertEquals(new BattleEvent.Immune(rock, Condition.SLEEP), events.getFirst());
    }

    @Test
    void conditionChanceFollowsLuckAndHalvesAgainstBosses() {
        Combatant lucky = new Combatant(Fighters.withLuck(5));
        Combatant plain = new Combatant(Fighters.withLuck(0));
        assertEquals(50, resolver.conditionChance(lucky, plain, 40, false));
        assertEquals(25, resolver.conditionChance(lucky, plain, 40, true));
        assertEquals(30, resolver.conditionChance(plain, lucky, 40, false));
        assertEquals(95, resolver.conditionChance(lucky, plain, 95, false));
        assertEquals(5, resolver.conditionChance(plain, lucky, 10, false));
    }

    @Test
    void silenceBlocksSpellsButNotTechniques() {
        Combatant mage = new Combatant(Fighters.caster(FIRE));
        Combatant warrior = new Combatant(Fighters.fighter(Resource.TP, 0));
        Combatant target = new Combatant(Fighters.target(100));
        Skill technique = new Skill("skill.warrior-1", Resource.TP, 40, DamageType.PHYSICAL, Reach.ONE, 25);
        mage.afflict(Condition.SILENCE);
        warrior.afflict(Condition.SILENCE);
        warrior.gainTp(40);
        Side foes = Fighters.enemies(null, target);
        assertThrows(IllegalStateException.class, () ->
                resolver.resolve(new Action.UseSkill(FIRE, target), mage, Fighters.heroes(null, mage), foes, events::add));
        assertEquals(40, mage.mana());
        resolver.resolve(new Action.UseSkill(technique, target), warrior, Fighters.heroes(null, warrior), foes, events::add);
        assertEquals(75, target.hp());
    }

    @Test
    void focusMultipliesTheNextDamagingSpellOnce() {
        Skill focus = new Skill("skill.mage-5", Resource.MANA, 6, DamageType.PHYSICAL, Reach.SELF, 0, new SkillEffect.Ready(Stance.FOCUS));
        Combatant mage = new Combatant(Fighters.caster(focus, FIRE));
        Combatant target = new Combatant(Fighters.target(100));
        Side own = Fighters.heroes(null, mage);
        Side foes = Fighters.enemies(null, target);
        resolver.resolve(new Action.UseSkill(focus, mage), mage, own, foes, events::add);
        assertEquals(new BattleEvent.Readied(mage, Stance.FOCUS), events.getFirst());
        resolver.resolve(new Action.UseSkill(FIRE, target), mage, own, foes, events::add);
        assertEquals(65, target.hp());
        resolver.resolve(new Action.UseSkill(FIRE, target), mage, own, foes, events::add);
        assertEquals(51, target.hp());
    }

    @Test
    void eachAgilityLevelAddsTenToTheEscapeChance() {
        Combatant hero = new Combatant(Fighters.agile(8));
        Side foes = Fighters.enemies(null, new Combatant(Fighters.agile(7)));
        hero.shift(Stat.AGILITY, 1);
        assertEquals(63, resolver.escapeChance(hero, foes));
        hero.shift(Stat.AGILITY, -2);
        assertEquals(43, resolver.escapeChance(hero, foes));
    }

    @Test
    void sleepAlwaysCostsTheActionAndParalysisHalfTheTime() {
        Combatant sleeper = new Combatant(Fighters.fighter());
        Combatant stiff = new Combatant(Fighters.fighter());
        sleeper.afflict(Condition.SLEEP);
        stiff.afflict(Condition.PARALYSIS);
        assertTrue(resolver.losesAction(sleeper, events::add));
        assertEquals(new BattleEvent.ActionLost(sleeper, Condition.SLEEP), events.getFirst());
        assertFalse(new Resolver(TestDice.rolling(50)).losesAction(stiff, events::add));
        assertTrue(new Resolver(TestDice.rolling(49)).losesAction(stiff, events::add));
        assertFalse(resolver.losesAction(new Combatant(Fighters.fighter()), events::add));
    }

    @Test
    void antidoteCuresPoisonOnlyAndRemedyCuresAnything() {
        Item antidote = new Item("item.antidote", new ItemEffect.Cure(Set.of(Condition.POISON)));
        Item remedy = new Item("item.remedy", new ItemEffect.Cure(EnumSet.allOf(Condition.class)));
        Combatant hero = new Combatant(Fighters.fighter());
        Side own = Side.heroes(List.of(hero), Bag.empty().add(antidote, 2).add(remedy, 1), null);
        Side foes = Fighters.enemies(null, new Combatant(Fighters.target(10)));
        hero.afflict(Condition.SLEEP);
        resolver.resolve(new Action.UseItem(antidote, hero), hero, own, foes, events::add);
        assertTrue(hero.has(Condition.SLEEP));
        resolver.resolve(new Action.UseItem(remedy, hero), hero, own, foes, events::add);
        assertFalse(hero.has(Condition.SLEEP));
        hero.afflict(Condition.POISON);
        resolver.resolve(new Action.UseItem(antidote, hero), hero, own, foes, events::add);
        assertFalse(hero.has(Condition.POISON));
        assertEquals(new BattleEvent.Recovered(hero, Condition.POISON), events.getLast());
    }

    @Test
    void boostItemRaisesOneLevel() {
        Item tonic = new Item("item.attack-boost", new ItemEffect.Boost(Stat.ATTACK));
        Combatant hero = new Combatant(Fighters.fighter());
        Side own = Side.heroes(List.of(hero), Bag.empty().add(tonic, 1), null);
        resolver.resolve(new Action.UseItem(tonic, hero), hero, own, Fighters.enemies(null, new Combatant(Fighters.target(10))), events::add);
        assertEquals(1, hero.level(Stat.ATTACK));
    }

    @Test
    void riderEffectsOnlyFollowHitsThatLand() {
        Skill venom = new Skill("skill.cave-spider-1", Resource.NONE, 0, DamageType.PHYSICAL, Reach.ONE, 10,
                new SkillEffect.Inflict(Condition.POISON, 95));
        Combatant spider = new Combatant(Fighters.target(34));
        Combatant hit = new Combatant(Fighters.fighter());
        Combatant dodged = new Combatant(Fighters.fighter());
        Side spiders = Fighters.enemies(null, spider);
        resolver.resolve(new Action.UseSkill(venom, hit), spider, spiders, Fighters.heroes(null, hit), events::add);
        new Resolver(TestDice.unlucky()).resolve(new Action.UseSkill(venom, dodged), spider, spiders, Fighters.heroes(null, dodged), events::add);
        assertTrue(hit.has(Condition.POISON));
        assertEquals(90, hit.hp());
        assertFalse(dodged.has(Condition.POISON));
        assertEquals(100, dodged.hp());
    }

    private Outcome inflict(Resolver resolver, Combatant user, Combatant target, Condition condition, int chance) {
        Skill skill = Fighters.effect("skill.fungus-1", Reach.ONE, new SkillEffect.Inflict(condition, chance));
        return resolver.resolve(new Action.UseSkill(skill, target), user, Fighters.enemies(null, user), Fighters.heroes(null, target), events::add);
    }
}
