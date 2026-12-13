package kairos.ui;

public final class Style {

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String GRAY = "\u001B[90m";

    private final boolean enabled;

    public Style(boolean enabled) {
        this.enabled = enabled;
    }

    public String bold(String text) {
        return apply(BOLD, text);
    }

    public String muted(String text) {
        return apply(GRAY, text);
    }

    private String apply(String code, String text) {
        return enabled ? code + text + RESET : text;
    }
}
