package todo.model;

public record ListName(String value) {
    public static final int MAX_LENGTH = 40;

    public ListName {
        value = value.strip();
        if (value.isEmpty() || value.codePointCount(0, value.length()) > MAX_LENGTH) {
            throw new BusinessRuleException("List name must be 1 to 40 characters.");
        }
    }
}
