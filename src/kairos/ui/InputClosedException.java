package kairos.ui;

public final class InputClosedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InputClosedException() {
        super("The input was closed");
    }
}
