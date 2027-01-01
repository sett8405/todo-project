package todo;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;
import todo.app.Main;

/**
 * Runs the whole program once for each scenario file and compares the output with the saved output.
 * A line "@days N" in a scenario moves the clock N days forward. Scenarios start on 2026-01-10.
 * With the argument "record", the output is saved instead of compared.
 */
public class ScenarioTest {

    private static final Path FOLDER = Path.of("test", "todo", "scenarios");

    public static void main(String[] args) throws IOException {
        boolean record = args.length > 0 && args[0].equals("record");
        int failed = 0;
        List<Path> inputs;
        try (Stream<Path> files = Files.list(FOLDER)) {
            inputs = files.filter(file -> file.toString().endsWith(".in.txt")).sorted().toList();
        }
        for (Path input : inputs) {
            Path expected = Path.of(input.toString().replace(".in.txt", ".out.txt"));
            String actual = run(Files.readString(input));
            if (record) {
                Files.writeString(expected, actual);
            } else if (!actual.equals(normalize(Files.readString(expected)))) {
                failed++;
                System.out.println("FAIL " + input.getFileName());
                System.out.println(actual);
                continue;
            }
            System.out.println((record ? "SAVED " : "PASS ") + input.getFileName());
        }
        System.out.println(inputs.size() - failed + " of " + inputs.size() + " scenarios OK");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static String run(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        TestClock clock = new TestClock();
        Main.run(new ScenarioReader(input, clock, out), out, clock);
        return normalize(buffer.toString(StandardCharsets.UTF_8));
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n");
    }

    /** Feeds the scenario lines and echoes them, so the saved output reads like a real session. */
    private static class ScenarioReader extends BufferedReader {

        private final TestClock clock;
        private final PrintStream out;

        ScenarioReader(String input, TestClock clock, PrintStream out) {
            super(new StringReader(input));
            this.clock = clock;
            this.out = out;
        }

        @Override
        public String readLine() throws IOException {
            String line = super.readLine();
            while (line != null && line.startsWith("@days ")) {
                clock.forward(Integer.parseInt(line.substring(6).strip()));
                line = super.readLine();
            }
            out.println(line == null ? "" : line);
            return line;
        }
    }

    private static class TestClock extends Clock {

        private Instant now = Instant.parse("2026-01-10T12:00:00Z");

        void forward(int days) {
            now = now.plus(Duration.ofDays(days));
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
