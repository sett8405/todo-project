package todo.model;

/** Value object: whether a task is done. */
public enum TaskStatus {
    NOT_DONE("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
