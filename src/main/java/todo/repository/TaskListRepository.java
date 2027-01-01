package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.TaskList;

public interface TaskListRepository {

    long nextId();

    void save(TaskList list);

    Optional<TaskList> findById(long listId);

    List<TaskList> findByOwnerId(long ownerId);

    void deleteById(long listId);
}
