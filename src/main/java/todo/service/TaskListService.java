package todo.service;

import java.util.List;
import todo.model.BusinessRuleException;
import todo.model.ListName;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.User;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;

public class TaskListService {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public TaskListService(TaskListRepository lists, TaskRepository tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public TaskList createList(String rawName) {
        User user = currentUser.requireUser();
        ListName name = new ListName(rawName);
        if (lists.findByOwnerId(user.id()).stream().anyMatch(list -> list.name().equals(name))) {
            throw new BusinessRuleException("You already have a list with this name.");
        }
        TaskList list = new TaskList(lists.nextId(), user.id(), name);
        lists.save(list);
        return list;
    }

    public List<ListSummary> showLists() {
        User user = currentUser.requireUser();
        return lists.findByOwnerId(user.id()).stream()
                .map(list -> new ListSummary(list, countRemainingTasks(list)))
                .toList();
    }

    public TaskList getList(long listId) {
        User user = currentUser.requireUser();
        return lists.findById(listId)
                .filter(list -> list.isOwnedBy(user.id()))
                .orElseThrow(() -> new BusinessRuleException("Item not found"));
    }

    public void deleteList(long listId) {
        TaskList list = getList(listId);
        if (!tasks.findByListId(list.id()).isEmpty()) {
            throw new BusinessRuleException("The list is not empty. Only an empty list can be deleted.");
        }
        lists.deleteById(list.id());
    }

    private long countRemainingTasks(TaskList list) {
        List<Task> listTasks = tasks.findByListId(list.id());
        return listTasks.stream().filter(task -> !task.isDone()).count();
    }
}
