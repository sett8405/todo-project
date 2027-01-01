package todo.repository.memory;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.model.User;
import todo.model.Username;
import todo.repository.UserRepository;

/** Keeps users in memory until the program ends. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(User user) {
        users.put(user.getId(), user);
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream().filter(user -> user.getUsername().equals(username)).findFirst();
    }
}
