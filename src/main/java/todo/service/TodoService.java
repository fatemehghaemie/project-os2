package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.model.BusinessRuleException;
import todo.model.Deadline;
import todo.model.ListName;
import todo.model.PasswordHash;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskList;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.model.User;
import todo.model.Username;

public class TodoService {
    private static final int MIN_PASSWORD_LENGTH = 8;

    private final Map<Long, User> users = new TreeMap<>();
    private final Map<Long, TaskList> lists = new TreeMap<>();
    private final Map<Long, Task> tasks = new TreeMap<>();
    private final PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();
    private final Clock clock;

    private long lastUserId;
    private long lastListId;
    private long lastTaskId;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    public void requireGuest() {
        if (currentUser != null) {
            throw new BusinessRuleException("Please log out first.");
        }
    }

    public User requireUser() {
        if (currentUser == null) {
            throw new BusinessRuleException("Please log in first.");
        }
        return currentUser;
    }

    public Optional<User> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    public User register(String rawUsername, String password) {
        requireGuest();
        Username username = new Username(rawUsername);
        if (password.isEmpty()) {
            throw new BusinessRuleException("Password is required.");
        }
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new BusinessRuleException("Password must have at least 8 characters.");
        }
        if (findUser(username).isPresent()) {
            throw new BusinessRuleException("This username is already taken.");
        }
        PasswordHash hash = passwordHasher.hash(password);
        User user = new User(++lastUserId, username, hash);
        users.put(user.id(), user);
        return user;
    }

    public User login(String rawUsername, String password) {
        requireGuest();
        User user = findUser(new Username(rawUsername))
                .filter(found -> passwordHasher.matches(password, found.passwordHash()))
                .orElseThrow(() -> new BusinessRuleException("Incorrect username or password."));
        currentUser = user;
        return user;
    }

    public void logout() {
        requireUser();
        currentUser = null;
    }

    private Optional<User> findUser(Username username) {
        return users.values().stream().filter(user -> user.username().equals(username)).findFirst();
    }

    public TaskList createList(String rawName) {
        User user = requireUser();
        ListName name = new ListName(rawName);
        if (listsOf(user).stream().anyMatch(list -> list.name().equals(name))) {
            throw new BusinessRuleException("You already have a list with this name.");
        }
        TaskList list = new TaskList(++lastListId, user.id(), name);
        lists.put(list.id(), list);
        return list;
    }

    public List<ListSummary> showLists() {
        User user = requireUser();
        return listsOf(user).stream()
                .map(list -> new ListSummary(list,
                        tasksIn(list).stream().filter(task -> !task.isDone()).count()))
                .toList();
    }

    public TaskList getList(long listId) {
        User user = requireUser();
        TaskList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(user.id())) {
            throw notFound();
        }
        return list;
    }

    public void deleteList(long listId) {
        TaskList list = getList(listId);
        if (!tasksIn(list).isEmpty()) {
            throw new BusinessRuleException("The list is not empty. Only an empty list can be deleted.");
        }
        lists.remove(list.id());
    }

    private List<TaskList> listsOf(User user) {
        return lists.values().stream().filter(list -> list.isOwnedBy(user.id())).toList();
    }

    public Task addTask(long listId, String rawTitle, Priority priority,
                        Optional<LocalDate> deadlineDate) {
        TaskList list = getList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        Optional<Deadline> deadline = deadlineDate.map(date -> Deadline.of(date, today()));
        Task task = Task.create(++lastTaskId, list.id(), title, priority, deadline);
        tasks.put(task.id(), task);
        return task;
    }

    public List<Task> showTasks(long listId) {
        return tasksIn(getList(listId));
    }

    public Task getTask(long taskId) {
        User user = requireUser();
        Task task = tasks.get(taskId);
        if (task == null || !lists.get(task.listId()).isOwnedBy(user.id())) {
            throw notFound();
        }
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
        tasks.put(edited.id(), edited);
        return edited;
    }

    public Task changeTaskStatus(long taskId, TaskStatus status) {
        Task changed = getTask(taskId).changeStatus(status);
        tasks.put(changed.id(), changed);
        return changed;
    }

    public void deleteTask(long taskId) {
        tasks.remove(getTask(taskId).id());
    }

    public List<OverdueTask> showOverdueTasks() {
        User user = requireUser();
        LocalDate today = today();
        List<OverdueTask> overdue = new ArrayList<>();
        for (TaskList list : listsOf(user)) {
            for (Task task : tasksIn(list)) {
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

    private List<Task> tasksIn(TaskList list) {
        return tasks.values().stream().filter(task -> task.listId() == list.id()).toList();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private BusinessRuleException notFound() {
        return new BusinessRuleException("Item not found");
    }
}
