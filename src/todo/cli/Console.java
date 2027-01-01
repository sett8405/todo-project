package todo.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import todo.model.AppException;

/** Reads answers from the user and prints text. */
public class Console {

    private final BufferedReader in;
    private final PrintStream out;

    public Console(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void print(String line) {
        out.println(line);
    }

    /** Returns the answer, or null when the input has ended. */
    public String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public long askId(String prompt) {
        try {
            return Long.parseLong(String.valueOf(ask(prompt)).strip());
        } catch (NumberFormatException e) {
            throw new AppException("شناسه باید عدد باشد.");
        }
    }
}
