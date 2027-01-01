package todo.cli;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import todo.model.Deadline;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.service.CurrentUser;
import todo.service.OverdueTask;
import todo.service.TaskListService;
import todo.service.TaskService;

public class TaskCommands {
    private final Console console;
    private final TaskService taskService;
    private final TaskListService listService;
    private final CurrentUser currentUser;

    public TaskCommands(Console console, TaskService taskService, TaskListService listService,
                        CurrentUser currentUser) {
        this.console = console;
        this.taskService = taskService;
        this.listService = listService;
        this.currentUser = currentUser;
    }

    public List<MenuItem> menuItems() {
        return List.of(
                new MenuItem(7, "Add task", this::addTask),
                new MenuItem(8, "Show tasks of a list", this::showTasks),
                new MenuItem(9, "Edit task", this::editTask),
                new MenuItem(10, "Change task status", this::changeTaskStatus),
                new MenuItem(11, "Delete task", this::deleteTask),
                new MenuItem(12, "Show overdue tasks", this::showOverdueTasks));
    }

    private void addTask() {
        currentUser.requireUser();
        long listId = listService.getList(console.askId("List ID: ")).id();
        String title = console.ask("Title: ");
        String priority = console.ask("Priority (1: Low, 2: Medium, 3: High): ");
        String deadline = console.ask("Deadline as YYYY-MM-DD (empty: no deadline): ");
        Task task = taskService.addTask(listId, title, Console.parsePriority(priority),
                deadline.isBlank() ? Optional.empty() : Optional.of(Console.parseDate(deadline)));
        console.print("Task added with ID " + task.id() + ".");
    }

    private void showTasks() {
        currentUser.requireUser();
        List<Task> tasks = taskService.showTasks(console.askId("List ID: "));
        if (tasks.isEmpty()) {
            console.print("This list has no tasks.");
        }
        for (Task task : tasks) {
            console.print(describe(task));
        }
    }

    private void editTask() {
        currentUser.requireUser();
        Task task = taskService.getTask(console.askId("Task ID: "));
        task.requireEditable();
        console.print(describe(task));
        String title = console.ask("New title (empty: keep): ");
        String priority = console.ask("New priority (1: Low, 2: Medium, 3: High, empty: keep): ");
        String deadline =
                console.ask("New deadline as YYYY-MM-DD (empty: keep, -: remove): ").strip();
        taskService.editTask(task.id(),
                title.isEmpty() ? task.title().value() : title,
                priority.isBlank() ? task.priority() : Console.parsePriority(priority),
                chooseDeadline(task, deadline));
        console.print("Task updated.");
    }

    private Optional<LocalDate> chooseDeadline(Task task, String answer) {
        if (answer.isEmpty()) {
            return task.deadline().map(Deadline::date);
        }
        if (answer.equals("-")) {
            return Optional.empty();
        }
        return Optional.of(Console.parseDate(answer));
    }

    private void changeTaskStatus() {
        currentUser.requireUser();
        long taskId = taskService.getTask(console.askId("Task ID: ")).id();
        TaskStatus status =
                Console.parseStatus(console.ask("New status (1: Done, 2: Not done): "));
        taskService.changeTaskStatus(taskId, status);
        console.print("Task status changed to '" + status.label() + "'.");
    }

    private void deleteTask() {
        currentUser.requireUser();
        Task task = taskService.getTask(console.askId("Task ID: "));
        String answer =
                console.ask("Delete task '" + task.title().value() + "'? (1: yes, 2: no): ").strip();
        if (answer.equals("1")) {
            taskService.deleteTask(task.id());
            console.print("Task deleted.");
        } else {
            console.print("Deletion cancelled. The task is still in the list.");
        }
    }

    private void showOverdueTasks() {
        List<OverdueTask> overdue = taskService.showOverdueTasks();
        if (overdue.isEmpty()) {
            console.print("You have no overdue tasks.");
        }
        for (OverdueTask item : overdue) {
            console.print(describe(item.task()) + " | List: " + item.listName().value());
        }
    }

    private String describe(Task task) {
        return "ID: " + task.id()
                + " | Title: " + task.title().value()
                + " | Priority: " + task.priority().label()
                + " | Deadline: " + task.deadline().map(d -> d.date().toString()).orElse("No deadline")
                + " | Status: " + task.status().label();
    }
}
