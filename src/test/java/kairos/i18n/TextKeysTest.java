package kairos.i18n;

import kairos.combat.Attribute;
import kairos.combat.Skill;
import kairos.content.CharacterClass;
import kairos.content.Dungeon;
import kairos.content.EnemyType;
import kairos.content.HeroSkill;
import kairos.content.ItemType;
import kairos.content.Material;
import kairos.content.Tier;
import kairos.content.WeaponFamily;
import kairos.game.Activity;
import kairos.game.Location;
import kairos.game.Lodging;
import kairos.game.Service;
import kairos.sim.Kit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextKeysTest {

    @Test
    void keysStayTheSameOnASystemInTurkish() {
        Locale previous = Locale.getDefault();
        Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        Locale format = Locale.getDefault(Locale.Category.FORMAT);
        Locale.setDefault(Locale.forLanguageTag("tr-TR"));
        try {
            Messages messages = Messages.load(Language.PORTUGUESE);
            for (String key : keys()) {
                assertTrue(key.matches("[a-z0-9.-]+"), key);
                assertDoesNotThrow(() -> messages.get(key, 1), key);
            }
        } finally {
            Locale.setDefault(previous);
            Locale.setDefault(Locale.Category.DISPLAY, display);
            Locale.setDefault(Locale.Category.FORMAT, format);
        }
    }

    private static List<String> keys() {
        List<String> keys = new ArrayList<>();
        add(keys, Attribute.values(), Attribute::nameKey);
        add(keys, CharacterClass.values(), CharacterClass::nameKey);
        add(keys, Dungeon.values(), Dungeon::nameKey);
        add(keys, EnemyType.values(), EnemyType::nameKey);
        add(keys, ItemType.values(), type -> type.item().nameKey());
        add(keys, Material.values(), Material::nameKey);
        add(keys, Tier.values(), Tier::nameKey);
        add(keys, WeaponFamily.values(), WeaponFamily::nameKey);
        add(keys, Activity.values(), Activity::nameKey);
        add(keys, Location.values(), Location::nameKey);
        add(keys, Lodging.values(), Lodging::nameKey);
        add(keys, Service.values(), Service::nameKey);
        add(keys, Kit.values(), Kit::nameKey);
        for (CharacterClass characterClass : CharacterClass.values()) {
            add(keys, HeroSkill.known(characterClass, Integer.MAX_VALUE).toArray(Skill[]::new), Skill::nameKey);
        }
        return keys;
    }

    private static <T> void add(List<String> keys, T[] values, Function<T, String> key) {
        Arrays.stream(values).map(key).forEach(keys::add);
    }
}
