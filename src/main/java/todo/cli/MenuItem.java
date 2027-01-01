package todo.cli;

public record MenuItem(int number, String label, Runnable action) {
}
