package todo.repository;

import java.util.Optional;
import todo.model.User;
import todo.model.Username;

/**
 * Stores users.
 * Every method throws {@link DataAccessException} if the data cannot be read or written.
 */
public interface UserRepository {

    /** Returns a new positive id that was never returned before. */
    long nextId();

    /** Adds the user, or replaces the stored user that has the same id. */
    void save(User user);

    /**
     * Finds a user by exact username.
     *
     * @return the user, or an empty Optional if the search worked but there is no such user; never null
     */
    Optional<User> findByUsername(Username username);
}
