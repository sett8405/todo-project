package todo.model;

/** Entity: a person who has an account. */
public class User {

    private final long id;
    private final Username username;
    private final String passwordHash;

    public User(long id, Username username, String passwordHash) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public long getId() {
        return id;
    }

    public Username getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
