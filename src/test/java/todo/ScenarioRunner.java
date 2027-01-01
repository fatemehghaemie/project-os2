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
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;

public class ScenarioRunner {
    private static final Path SCENARIOS = Path.of("src", "test", "resources", "scenarios");

    public static void main(String[] args) throws IOException {
        boolean record = args.length > 0 && args[0].equals("record");
        PrintStream console = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        List<Path> inputs;
        try (Stream<Path> files = Files.list(SCENARIOS)) {
            inputs = files.filter(file -> file.toString().endsWith(".input.txt")).sorted().toList();
        }
        int failures = 0;
        for (Path input : inputs) {
            String name = input.getFileName().toString().replace(".input.txt", "");
            Path expected = SCENARIOS.resolve(name + ".output.txt");
            String actual = play(Files.readString(input));
            if (record) {
                Files.writeString(expected, actual);
                console.println("RECORDED " + name);
            } else if (normalize(Files.readString(expected)).equals(actual)) {
                console.println("SAME     " + name);
            } else {
                failures++;
                console.println("DIFFERENT " + name);
            }
        }
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static String play(String scenario) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        AdjustableClock clock = new AdjustableClock();
        Main.run(new ScenarioReader(scenario, out, clock), out, clock);
        return normalize(bytes.toString(StandardCharsets.UTF_8));
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n");
    }

    private static class ScenarioReader extends BufferedReader {
        private final PrintStream out;
        private final AdjustableClock clock;

        ScenarioReader(String scenario, PrintStream out, AdjustableClock clock) {
            super(new StringReader(scenario));
            this.out = out;
            this.clock = clock;
        }

        @Override
        public String readLine() throws IOException {
            String line = super.readLine();
            while (line != null && line.startsWith("@today ")) {
                clock.today = LocalDate.parse(line.substring("@today ".length()).strip());
                line = super.readLine();
            }
            if (line != null) {
                out.println(line);
            }
            return line;
        }
    }

    private static class AdjustableClock extends Clock {
        private LocalDate today = LocalDate.of(2027, 1, 10);

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return today.atStartOfDay(ZoneOffset.UTC).toInstant();
        }
    }
}
