package todo.model;

public record TaskTitle(String value) {
    public static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = value.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > MAX_LENGTH) {
            throw new BusinessRuleException("Task title must be 1 to 80 characters.");
        }
    }
}
