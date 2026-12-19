package kairos.i18n;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public final class Messages {

    private static final String BUNDLE = "kairos.i18n.messages";

    private final ResourceBundle bundle;
    private final Language language;

    private Messages(ResourceBundle bundle, Language language) {
        this.bundle = bundle;
        this.language = language;
    }

    public static Messages load(Language language) {
        ResourceBundle.Control control = ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);
        return new Messages(ResourceBundle.getBundle(BUNDLE, language.locale(), control), language);
    }

    public Language language() {
        return language;
    }

    public String get(String key, Object... args) {
        return new MessageFormat(bundle.getString(key), language.locale()).format(args);
    }
}
