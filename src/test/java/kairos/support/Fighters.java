package kairos.support;

import kairos.combat.Affinities;
import kairos.combat.Affinity;
import kairos.combat.Attributes;
import kairos.combat.Bag;
import kairos.combat.Combatant;
import kairos.combat.DamageType;
import kairos.combat.Gear;
import kairos.combat.Profile;
import kairos.combat.Reach;
import kairos.combat.Resource;
import kairos.combat.Side;
import kairos.combat.Skill;
import kairos.combat.SkillEffect;
import kairos.combat.Tactic;

import java.util.List;

public final class Fighters {

    private static final int STRENGTH = 10;
    private static final int MAGIC = 10;
    private static final int ATTACK_POWER = 10;

    private Fighters() {
    }

    public static Profile fighter() {
        return fighter(Resource.NONE, 0);
    }

    public static Profile fighter(Resource resource, int maxMana) {
        return profile("class.warrior", 100, 0, 0, resource, maxMana, Affinities.none(), List.of());
    }

    public static Profile caster(Skill... skills) {
        return profile("class.mage", 100, 0, 0, Resource.MANA, 40, Affinities.none(), List.of(skills));
    }

    public static Profile agile(int agility) {
        return profile("class.warrior", 100, 0, agility, Resource.NONE, 0, Affinities.none(), List.of());
    }

    public static Profile target(int hp) {
        return target(hp, Affinities.none());
    }

    public static Profile target(int hp, Affinities affinities) {
        return profile("enemy.wolf", hp, 0, 0, Resource.NONE, 0, affinities, List.of());
    }

    public static Profile armored(int vitality) {
        return profile("enemy.wolf", 100, vitality, 0, Resource.NONE, 0, Affinities.none(), List.of());
    }

    public static Profile withLuck(int luck) {
        Attributes attributes = new Attributes(STRENGTH, MAGIC, 0, 0, luck);
        return new Profile("class.warrior", attributes, 100, 0, Resource.NONE, Gear.NONE, ATTACK_POWER, Affinities.none(), List.of());
    }

    public static Profile profile(String nameKey, int hp, int vitality, int agility, Resource resource, int maxMana,
                                  Affinities affinities, List<Skill> skills) {
        Attributes attributes = new Attributes(STRENGTH, MAGIC, vitality, agility, 0);
        return new Profile(nameKey, attributes, hp, maxMana, resource, Gear.NONE, ATTACK_POWER, affinities, skills);
    }

    public static Affinities against(Affinity affinity, DamageType type) {
        return Affinities.none().with(affinity, type);
    }

    public static Skill effect(String nameKey, Reach reach, SkillEffect effect) {
        return new Skill(nameKey, Resource.NONE, 0, DamageType.PHYSICAL, reach, 0, effect);
    }

    public static Side heroes(Tactic tactic, Combatant... members) {
        return Side.heroes(List.of(members), Bag.empty(), tactic);
    }

    public static Side enemies(Tactic tactic, Combatant... members) {
        return Side.enemies(List.of(members), 1, false, false, tactic);
    }

    public static Side boss(Tactic tactic, Combatant member) {
        return Side.enemies(List.of(member), 2, false, true, tactic);
    }
}
