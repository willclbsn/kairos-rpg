package kairos.i18n;

import java.util.Locale;

public enum Language {
    PORTUGUESE("pt-BR"),
    ENGLISH("en");

    private final Locale locale;

    Language(String tag) {
        this.locale = Locale.forLanguageTag(tag);
    }

    public static Language of(Locale locale) {
        for (Language language : values()) {
            if (language.locale.getLanguage().equals(locale.getLanguage())) {
                return language;
            }
        }
        return ENGLISH;
    }

    public static Language system() {
        return of(Locale.getDefault(Locale.Category.DISPLAY));
    }

    public Locale locale() {
        return locale;
    }

    public Language next() {
        Language[] languages = values();
        return languages[(ordinal() + 1) % languages.length];
    }
}
