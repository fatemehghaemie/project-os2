package todo.model;

public record Username(String value) {
    public Username {
        value = value.strip();
        if (value.isEmpty()) {
            throw new BusinessRuleException("Username is required.");
        }
    }
}
