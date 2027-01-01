package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import todo.model.BusinessRuleException;
import todo.model.Deadline;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.model.User;
import todo.repository.TaskListRepository;
import todo.repository.TaskRepository;

public class TaskService {
    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;
    private final Clock clock;

    public TaskService(TaskListRepository lists, TaskRepository tasks, CurrentUser currentUser,
                       Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public Task addTask(long listId, String rawTitle, Priority priority,
                        Optional<LocalDate> deadlineDate) {
        requireOwnList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        Optional<Deadline> deadline = deadlineDate.map(date -> Deadline.of(date, today()));
        Task task = Task.create(tasks.nextId(), listId, title, priority, deadline);
        tasks.save(task);
        return task;
    }

    public List<Task> showTasks(long listId) {
        requireOwnList(listId);
        return tasks.findByListId(listId);
    }

    public Task getTask(long taskId) {
        currentUser.requireUser();
        Task task = tasks.findById(taskId).orElseThrow(this::notFound);
        requireOwnList(task.listId());
        return task;
    }

    public Task editTask(long taskId, String rawTitle, Priority priority,
                         Optional<LocalDate> deadlineDate) {
        Task task = getTask(taskId);
        task.requireEditable();
        TaskTitle title = new TaskTitle(rawTitle);
        boolean sameDeadline = deadlineDate.equals(task.deadline().map(Deadline::date));
        Optional<Deadline> deadline = sameDeadline
                ? task.deadline()
                : deadlineDate.map(date -> Deadline.of(date, today()));
        Task edited = task.edit(title, priority, deadline);
        tasks.save(edited);
        return edited;
    }

    public Task changeTaskStatus(long taskId, TaskStatus status) {
        Task changed = getTask(taskId).changeStatus(status);
        tasks.save(changed);
        return changed;
    }

    public void deleteTask(long taskId) {
        tasks.deleteById(getTask(taskId).id());
    }

    public List<OverdueTask> showOverdueTasks() {
        User user = currentUser.requireUser();
        LocalDate today = today();
        List<OverdueTask> overdue = new ArrayList<>();
        for (TaskList list : lists.findByOwnerId(user.id())) {
            for (Task task : tasks.findByListId(list.id())) {
                if (task.isOverdue(today)) {
                    overdue.add(new OverdueTask(task, list.name()));
                }
            }
        }
        overdue.sort(Comparator
                .comparing((OverdueTask item) -> item.task().deadline().orElseThrow().date())
                .thenComparing(item -> item.task().id()));
        return overdue;
    }

    private void requireOwnList(long listId) {
        User user = currentUser.requireUser();
        lists.findById(listId)
                .filter(list -> list.isOwnedBy(user.id()))
                .orElseThrow(this::notFound);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private BusinessRuleException notFound() {
        return new BusinessRuleException("Item not found");
    }
}
