package todo.model;

public record TaskList(long id, long ownerId, ListName name) {

    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }
}
