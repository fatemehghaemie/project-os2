package todo.cli;

import java.util.List;
import todo.service.AuthService;

public class AuthCommands {
    private final Console console;
    private final AuthService authService;

    public AuthCommands(Console console, AuthService authService) {
        this.console = console;
        this.authService = authService;
    }

    public List<MenuItem> menuItems() {
        return List.of(
                new MenuItem(1, "Register", this::register),
                new MenuItem(2, "Log in", this::login),
                new MenuItem(3, "Log out", this::logout));
    }

    private void register() {
        authService.requireGuest();
        String username = console.ask("Username: ");
        String password = console.ask("Password: ");
        authService.register(username, password);
        console.print("Account created. Please log in.");
    }

    private void login() {
        authService.requireGuest();
        String username = console.ask("Username: ");
        String password = console.ask("Password: ");
        authService.login(username, password);
        console.print("Logged in.");
    }

    private void logout() {
        authService.logout();
        console.print("Logged out.");
    }
}
