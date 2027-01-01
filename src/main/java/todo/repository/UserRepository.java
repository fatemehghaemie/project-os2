package todo.repository;

import java.util.Optional;
import todo.model.User;
import todo.model.Username;

public interface UserRepository {

    long nextId();

    void save(User user);

    Optional<User> findByUsername(Username username);
}
