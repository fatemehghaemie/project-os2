package todo.cli;

import java.util.List;
import todo.model.BusinessRuleException;
import todo.service.AuthService;

public class Menu {
    private final Console console;
    private final AuthService authService;
    private final List<MenuItem> items;

    public Menu(Console console, AuthService authService, List<MenuItem> items) {
        this.console = console;
        this.authService = authService;
        this.items = List.copyOf(items);
    }

    public void run() {
        try {
            while (true) {
                show();
                String choice = console.ask("Option: ").strip();
                if (choice.equals("0")) {
                    break;
                }
                execute(choice);
            }
        } catch (EndOfInputException e) {
            console.print("");
        }
        console.print("Goodbye");
    }

    private void show() {
        String name = authService.loggedInUser().map(user -> user.username().value()).orElse("Guest");
        console.print("");
        console.print("=== Todo App | " + name + " ===");
        for (MenuItem item : items) {
            console.print(item.number() + ". " + item.label());
        }
        console.print("0. Exit");
    }

    private void execute(String choice) {
        try {
            items.stream()
                    .filter(item -> String.valueOf(item.number()).equals(choice))
                    .findFirst()
                    .orElseThrow(() -> new BusinessRuleException("Invalid option."))
                    .action().run();
        } catch (BusinessRuleException e) {
            console.print("Error: " + e.getMessage());
        }
    }
}
