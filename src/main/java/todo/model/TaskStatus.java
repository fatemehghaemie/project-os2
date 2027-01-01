package todo.model;

public enum TaskStatus {
    NOT_DONE("Not done"), DONE("Done");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
