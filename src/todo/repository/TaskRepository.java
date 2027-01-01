package todo.repository;

import java.util.List;
import java.util.Optional;
import todo.model.Task;

/**
 * Stores tasks. It does not check who owns a task; that is the job of the service.
 * Every method throws {@link DataAccessException} if the data cannot be read or written.
 */
public interface TaskRepository {

    /** Returns a new positive id that was never returned before. */
    long nextId();

    /** Adds the task, or replaces the stored task that has the same id. */
    void save(Task task);

    /**
     * Finds a task by id.
     *
     * @return the task, or an empty Optional if the search worked but there is no such task; never null
     */
    Optional<Task> findById(long id);

    /**
     * Finds all tasks of one list, ordered by id.
     *
     * @return the tasks, or an empty List if the search worked but the list has no task; never null
     */
    List<Task> findByListId(long listId);

    /** Removes the task. Does nothing if the id does not exist. */
    void deleteById(long id);
}
