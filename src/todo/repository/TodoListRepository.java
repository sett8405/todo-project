package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.TodoList;

/**
 * Stores lists. It does not check who owns a list; that is the job of the service.
 * Every method throws {@link DataAccessException} if the data cannot be read or written.
 */
public interface TodoListRepository {

    /** Returns a new positive id that was never returned before. */
    long nextId();

    /** Adds the list, or replaces the stored list that has the same id. */
    void save(TodoList list);

    /**
     * Finds a list by id.
     *
     * @return the list, or an empty Optional if the search worked but there is no such list; never null
     */
    Optional<TodoList> findById(long id);

    /**
     * Finds all lists of one user, ordered by id.
     *
     * @return the lists, or an empty List if the search worked but the user has no list; never null
     */
    List<TodoList> findByOwnerId(long ownerId);

    /** Removes the list. Does nothing if the id does not exist. */
    void deleteById(long id);
}
