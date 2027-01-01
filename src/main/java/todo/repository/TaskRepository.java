package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.Task;

public interface TaskRepository {

    long nextId();

    void save(Task task);

    Optional<Task> findById(long taskId);

    List<Task> findByListId(long listId);

    void deleteById(long taskId);
}
