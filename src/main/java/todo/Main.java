package todo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import todo.cli.AuthCommands;
import todo.cli.Console;
import todo.cli.Menu;
import todo.cli.MenuItem;
import todo.cli.TaskCommands;
import todo.cli.TaskListCommands;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskListRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.service.AuthService;
import todo.service.Pbkdf2PasswordHasher;
import todo.service.TaskListService;
import todo.service.TaskService;

public class Main {
    public static void main(String[] args) {
        run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                Clock.systemDefaultZone());
    }

    static void run(BufferedReader in, PrintStream out, Clock clock) {
        UserRepository users = new InMemoryUserRepository();
        TaskListRepository lists = new InMemoryTaskListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();

        AuthService authService = new AuthService(users, new Pbkdf2PasswordHasher());
        TaskListService listService = new TaskListService(lists, tasks, authService);
        TaskService taskService = new TaskService(lists, tasks, authService, clock);

        Console console = new Console(in, out);
        List<MenuItem> items = new ArrayList<>();
        items.addAll(new AuthCommands(console, authService).menuItems());
        items.addAll(new TaskListCommands(console, listService, authService).menuItems());
        items.addAll(new TaskCommands(console, taskService, listService, authService).menuItems());

        new Menu(console, authService, items).run();
    }
}
