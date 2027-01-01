package todo.repository.memory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.model.TaskList;
import todo.repository.TaskListRepository;

public class InMemoryTaskListRepository implements TaskListRepository {
    private final Map<Long, TaskList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.id(), list);
    }

    @Override
    public Optional<TaskList> findById(long listId) {
        return Optional.ofNullable(lists.get(listId));
    }

    @Override
    public List<TaskList> findByOwnerId(long ownerId) {
        return lists.values().stream().filter(list -> list.isOwnedBy(ownerId)).toList();
    }

    @Override
    public void deleteById(long listId) {
        lists.remove(listId);
    }
}
