package todo.cli;

import java.util.List;
import todo.service.CurrentUser;
import todo.service.ListSummary;
import todo.service.TaskListService;

public class TaskListCommands {
    private final Console console;
    private final TaskListService listService;
    private final CurrentUser currentUser;

    public TaskListCommands(Console console, TaskListService listService, CurrentUser currentUser) {
        this.console = console;
        this.listService = listService;
        this.currentUser = currentUser;
    }

    public List<MenuItem> menuItems() {
        return List.of(
                new MenuItem(4, "Create list", this::createList),
                new MenuItem(5, "Show lists", this::showLists),
                new MenuItem(6, "Delete list", this::deleteList));
    }

    private void createList() {
        currentUser.requireUser();
        String name = console.ask("List name: ");
        console.print("List created with ID " + listService.createList(name).id() + ".");
    }

    private void showLists() {
        List<ListSummary> summaries = listService.showLists();
        if (summaries.isEmpty()) {
            console.print("You have no lists yet.");
        }
        for (ListSummary summary : summaries) {
            console.print("ID: " + summary.list().id()
                    + " | Name: " + summary.list().name().value()
                    + " | Remaining tasks: " + summary.remainingTasks());
        }
    }

    private void deleteList() {
        currentUser.requireUser();
        listService.deleteList(console.askId("List ID: "));
        console.print("List deleted.");
    }
}
