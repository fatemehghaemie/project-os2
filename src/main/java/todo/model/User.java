package todo.model;

public record User(long id, Username username, PasswordHash passwordHash) {
}
