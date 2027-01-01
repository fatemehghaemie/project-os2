package todo.repository.memory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.model.Task;
import todo.repository.TaskRepository;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.id(), task);
    }

    @Override
    public Optional<Task> findById(long taskId) {
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override
    public List<Task> findByListId(long listId) {
        return tasks.values().stream().filter(task -> task.listId() == listId).toList();
    }

    @Override
    public void deleteById(long taskId) {
        tasks.remove(taskId);
    }
}
