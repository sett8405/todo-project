package todo.service;

import java.util.List;
import todo.model.AppException;
import todo.model.ListName;
import todo.model.TodoList;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;

/** Stories 4 to 6: create, show and delete lists. */
public class TodoListService {

    private final TodoListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public TodoListService(TodoListRepository lists, TaskRepository tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public TodoList createList(String name) {
        long userId = currentUser.requireId();
        ListName listName = new ListName(name);
        if (lists.findByOwnerId(userId).stream().anyMatch(list -> list.getName().equals(listName))) {
            throw new AppException("فهرستی با این نام دارید.");
        }
        TodoList list = new TodoList(lists.nextId(), userId, listName);
        lists.save(list);
        return list;
    }

    public List<ListSummary> getLists() {
        return lists.findByOwnerId(currentUser.requireId()).stream()
                .map(list -> new ListSummary(list, countRemaining(list)))
                .toList();
    }

    /** Returns a list of the current user. A list of another user is reported as not found. */
    public TodoList getList(long listId) {
        long userId = currentUser.requireId();
        return lists.findById(listId)
                .filter(list -> list.isOwnedBy(userId))
                .orElseThrow(() -> new AppException("مورد یافت نشد"));
    }

    public void deleteList(long listId) {
        getList(listId);
        if (!tasks.findByListId(listId).isEmpty()) {
            throw new AppException("فهرست خالی نیست؛ فقط فهرست خالی قابل حذف است.");
        }
        lists.deleteById(listId);
    }

    private long countRemaining(TodoList list) {
        return tasks.findByListId(list.getId()).stream().filter(task -> !task.isDone()).count();
    }
}
