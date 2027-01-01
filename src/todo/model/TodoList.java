package todo.model;

/** Entity: a named list that belongs to one user. */
public class TodoList {

    private final long id;
    private final long ownerId;
    private final ListName name;

    public TodoList(long id, long ownerId, ListName name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public ListName getName() {
        return name;
    }

    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }
}
