package todo.app;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import todo.service.TodoService;
import todo.ui.ConsoleUi;

/** Starts the program. */
public class Main {

    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        run(in, out, Clock.systemDefaultZone());
    }

    public static void run(BufferedReader in, PrintStream out, Clock clock) {
        new ConsoleUi(new TodoService(clock), in, out).run();
    }
}
