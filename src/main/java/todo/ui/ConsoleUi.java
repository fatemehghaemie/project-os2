package todo.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Optional;
import todo.model.BusinessRuleException;
import todo.model.Deadline;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.service.ListSummary;
import todo.service.OverdueTask;
import todo.service.TodoService;

public class ConsoleUi {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleUi(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() {
        try {
            while (true) {
                printMenu();
                String choice = ask("Option: ").strip();
                if (choice.equals("0")) {
                    break;
                }
                try {
                    execute(choice);
                } catch (BusinessRuleException e) {
                    out.println("Error: " + e.getMessage());
                }
            }
        } catch (EndOfInput e) {
            out.println();
        }
        out.println("Goodbye");
    }

    private void printMenu() {
        out.println();
        out.println("=== Todo App | "
                + service.currentUser().map(user -> user.username().value()).orElse("Guest") + " ===");
        out.println("1. Register");
        out.println("2. Log in");
        out.println("3. Log out");
        out.println("4. Create list");
        out.println("5. Show lists");
        out.println("6. Delete list");
        out.println("7. Add task");
        out.println("8. Show tasks of a list");
        out.println("9. Edit task");
        out.println("10. Change task status");
        out.println("11. Delete task");
        out.println("12. Show overdue tasks");
        out.println("0. Exit");
    }

    private void execute(String choice) {
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> logout();
            case "4" -> createList();
            case "5" -> showLists();
            case "6" -> deleteList();
            case "7" -> addTask();
            case "8" -> showTasks();
            case "9" -> editTask();
            case "10" -> changeTaskStatus();
            case "11" -> deleteTask();
            case "12" -> showOverdueTasks();
            default -> throw new BusinessRuleException("Invalid option.");
        }
    }

    private void register() {
        service.requireGuest();
        String username = ask("Username: ");
        String password = ask("Password: ");
        service.register(username, password);
        out.println("Account created. Please log in.");
    }

    private void login() {
        service.requireGuest();
        String username = ask("Username: ");
        String password = ask("Password: ");
        service.login(username, password);
        out.println("Logged in.");
    }

    private void logout() {
        service.logout();
        out.println("Logged out.");
    }

    private void createList() {
        service.requireUser();
        String name = ask("List name: ");
        out.println("List created with ID " + service.createList(name).id() + ".");
    }

    private void showLists() {
        List<ListSummary> summaries = service.showLists();
        if (summaries.isEmpty()) {
            out.println("You have no lists yet.");
        }
        for (ListSummary summary : summaries) {
            out.println("ID: " + summary.list().id()
                    + " | Name: " + summary.list().name().value()
                    + " | Remaining tasks: " + summary.remainingTasks());
        }
    }

    private void deleteList() {
        service.requireUser();
        service.deleteList(askId("List ID: "));
        out.println("List deleted.");
    }

    private void addTask() {
        service.requireUser();
        long listId = service.getList(askId("List ID: ")).id();
        String title = ask("Title: ");
        String priority = ask("Priority (1: Low, 2: Medium, 3: High): ");
        String deadline = ask("Deadline as YYYY-MM-DD (empty: no deadline): ");
        Task task = service.addTask(listId, title, parsePriority(priority),
                deadline.isBlank() ? Optional.empty() : Optional.of(parseDate(deadline)));
        out.println("Task added with ID " + task.id() + ".");
    }

    private void showTasks() {
        service.requireUser();
        List<Task> tasks = service.showTasks(askId("List ID: "));
        if (tasks.isEmpty()) {
            out.println("This list has no tasks.");
        }
        for (Task task : tasks) {
            out.println(describe(task));
        }
    }

    private void editTask() {
        service.requireUser();
        Task task = service.getTask(askId("Task ID: "));
        task.requireEditable();
        out.println(describe(task));
        String title = ask("New title (empty: keep): ");
        String priority = ask("New priority (1: Low, 2: Medium, 3: High, empty: keep): ");
        String deadline = ask("New deadline as YYYY-MM-DD (empty: keep, -: remove): ").strip();
        Optional<LocalDate> newDeadline;
        if (deadline.isEmpty()) {
            newDeadline = task.deadline().map(Deadline::date);
        } else if (deadline.equals("-")) {
            newDeadline = Optional.empty();
        } else {
            newDeadline = Optional.of(parseDate(deadline));
        }
        service.editTask(task.id(),
                title.isEmpty() ? task.title().value() : title,
                priority.isBlank() ? task.priority() : parsePriority(priority),
                newDeadline);
        out.println("Task updated.");
    }

    private void changeTaskStatus() {
        service.requireUser();
        long taskId = service.getTask(askId("Task ID: ")).id();
        TaskStatus status = switch (ask("New status (1: Done, 2: Not done): ").strip()) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.NOT_DONE;
            default -> throw new BusinessRuleException("Invalid status.");
        };
        service.changeTaskStatus(taskId, status);
        out.println("Task status changed to '" + status.label() + "'.");
    }

    private void deleteTask() {
        service.requireUser();
        Task task = service.getTask(askId("Task ID: "));
        String answer = ask("Delete task '" + task.title().value() + "'? (1: yes, 2: no): ").strip();
        if (answer.equals("1")) {
            service.deleteTask(task.id());
            out.println("Task deleted.");
        } else {
            out.println("Deletion cancelled. The task is still in the list.");
        }
    }

    private void showOverdueTasks() {
        List<OverdueTask> overdue = service.showOverdueTasks();
        if (overdue.isEmpty()) {
            out.println("You have no overdue tasks.");
        }
        for (OverdueTask item : overdue) {
            out.println(describe(item.task()) + " | List: " + item.listName().value());
        }
    }

    private String describe(Task task) {
        return "ID: " + task.id()
                + " | Title: " + task.title().value()
                + " | Priority: " + task.priority().label()
                + " | Deadline: " + task.deadline().map(d -> d.date().toString()).orElse("No deadline")
                + " | Status: " + task.status().label();
    }

    private long askId(String prompt) {
        try {
            return Long.parseLong(ask(prompt).strip());
        } catch (NumberFormatException e) {
            throw new BusinessRuleException("ID must be a number.");
        }
    }

    private Priority parsePriority(String text) {
        return switch (text.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new BusinessRuleException("Priority must be Low, Medium or High.");
        };
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new BusinessRuleException("Deadline must be a valid Gregorian date.");
        }
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInput();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static class EndOfInput extends RuntimeException {
    }
}
