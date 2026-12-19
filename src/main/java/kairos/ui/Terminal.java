package kairos.ui;

import kairos.i18n.Messages;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.OptionalInt;
import java.util.Scanner;

public final class Terminal {

    private final Scanner input;
    private final PrintStream output;
    private final Messages messages;

    public Terminal(InputStream input, PrintStream output, Messages messages) {
        this(new Scanner(input), output, messages);
    }

    private Terminal(Scanner input, PrintStream output, Messages messages) {
        this.input = input;
        this.output = output;
        this.messages = messages;
    }

    public Terminal withMessages(Messages messages) {
        return new Terminal(input, output, messages);
    }

    public void show(String text) {
        output.println(text);
    }

    public void blankLine() {
        output.println();
    }

    public OptionalInt readNumber(int min, int max) {
        while (true) {
            OptionalInt number = readNumber();
            if (number.isEmpty() || (number.getAsInt() >= min && number.getAsInt() <= max)) {
                return number;
            }
            show(messages.get("error.invalid-option"));
        }
    }

    public OptionalInt readNumber() {
        while (true) {
            output.print(messages.get("prompt.option") + " ");
            if (!input.hasNextLine()) {
                output.println();
                return OptionalInt.empty();
            }
            String line = input.nextLine().trim();
            try {
                return OptionalInt.of(Integer.parseInt(line));
            } catch (NumberFormatException e) {
                show(messages.get("error.not-a-number"));
            }
        }
    }
}
