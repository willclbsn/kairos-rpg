package kairos.i18n;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextsTest {

    private static final Pattern ARGUMENT = Pattern.compile("\\{(\\d+)");
    private static final Properties PORTUGUESE = load("messages.properties");
    private static final Properties ENGLISH = load("messages_en.properties");

    @Test
    void bothLanguagesHaveTheSameKeys() {
        assertEquals(PORTUGUESE.stringPropertyNames(), ENGLISH.stringPropertyNames());
    }

    @Test
    void eachTextUsesTheSameArgumentsInBothLanguages() {
        for (String key : PORTUGUESE.stringPropertyNames()) {
            assertEquals(arguments(PORTUGUESE.getProperty(key)), arguments(ENGLISH.getProperty(key, "")), key);
        }
    }

    @Test
    void eachTextKeepsTheSameIndentationInBothLanguages() {
        for (String key : PORTUGUESE.stringPropertyNames()) {
            assertEquals(indentation(PORTUGUESE.getProperty(key)), indentation(ENGLISH.getProperty(key, "")), key);
        }
    }

    @Test
    void everyTextIsAValidMessagePattern() {
        for (Properties texts : new Properties[] {PORTUGUESE, ENGLISH}) {
            for (String key : texts.stringPropertyNames()) {
                assertDoesNotThrow(() -> new MessageFormat(texts.getProperty(key)), key);
            }
        }
    }

    @Test
    void apostrophesComeInPairsBecauseMessageFormatDropsASingleOne() {
        for (Properties texts : new Properties[] {PORTUGUESE, ENGLISH}) {
            for (String key : texts.stringPropertyNames()) {
                assertFalse(texts.getProperty(key).replace("''", "").contains("'"), key);
            }
        }
    }

    @Test
    void englishTextsUseOnlyAsciiSoEveryTerminalShowsThem() {
        for (String key : ENGLISH.stringPropertyNames()) {
            assertTrue(ENGLISH.getProperty(key).chars().allMatch(c -> c < 128), key);
        }
    }

    private static Set<String> arguments(String text) {
        Set<String> found = new TreeSet<>();
        Matcher matcher = ARGUMENT.matcher(text);
        while (matcher.find()) {
            found.add(matcher.group(1));
        }
        return found;
    }

    private static int indentation(String text) {
        return text.length() - text.stripLeading().length();
    }

    private static Properties load(String name) {
        Properties texts = new Properties();
        try (InputStream in = TextsTest.class.getResourceAsStream("/kairos/i18n/" + name)) {
            texts.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return texts;
    }
}
