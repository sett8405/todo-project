package todo.repository.memory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import todo.model.TodoList;
import todo.repository.TodoListRepository;

/** Keeps lists in memory until the program ends. */
public class InMemoryTodoListRepository implements TodoListRepository {

    private final Map<Long, TodoList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(TodoList list) {
        lists.put(list.getId(), list);
    }

    @Override
    public Optional<TodoList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TodoList> findByOwnerId(long ownerId) {
        return lists.values().stream().filter(list -> list.isOwnedBy(ownerId)).toList();
    }

    @Override
    public void deleteById(long id) {
        lists.remove(id);
    }
}
