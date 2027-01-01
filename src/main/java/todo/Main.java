package todo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import todo.service.TodoService;
import todo.ui.ConsoleUi;

public class Main {
    public static void main(String[] args) {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                Clock.systemDefaultZone());
    }

    static void run(BufferedReader in, PrintStream out, Clock clock) {
        new ConsoleUi(new TodoService(clock), in, out).run();
    }
}
