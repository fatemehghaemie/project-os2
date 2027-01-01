package todo.service;

import todo.model.PasswordHash;

public interface PasswordHasher {

    PasswordHash hash(String password);

    boolean matches(String password, PasswordHash hash);
}
