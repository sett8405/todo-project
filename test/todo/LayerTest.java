package todo;

import java.time.Clock;
import java.util.List;
import java.util.Optional;
import todo.model.AppException;
import todo.model.Priority;
import todo.model.TaskStatus;
import todo.model.TodoList;
import todo.model.User;
import todo.model.Username;
import todo.repository.DataAccessException;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;
import todo.repository.UserRepository;
import todo.repository.memory.InMemoryTaskRepository;
import todo.repository.memory.InMemoryTodoListRepository;
import todo.repository.memory.InMemoryUserRepository;
import todo.service.AuthService;
import todo.service.Pbkdf2PasswordHasher;
import todo.service.Session;
import todo.service.TaskService;
import todo.service.TodoListService;

/** Checks things that cannot be seen in the menu: login checks in services, hashes and repository contracts. */
public class LayerTest {

    private static int failed;

    public static void main(String[] args) {
        passwordIsStoredAsHash();
        servicesNeedLogin();
        emptyResultIsNotAnError();
        dataAccessErrorIsNotAnEmptyResult();
        System.out.println(failed == 0 ? "All layer checks OK" : failed + " checks failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void passwordIsStoredAsHash() {
        UserRepository users = new InMemoryUserRepository();
        new AuthService(users, new Pbkdf2PasswordHasher(), new Session()).register("ali", "password1");
        User user = users.findByUsername(new Username("ali")).orElseThrow();
        check("password is not stored as plain text", !user.getPasswordHash().contains("password1"));
    }

    private static void servicesNeedLogin() {
        TodoListRepository lists = new InMemoryTodoListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        Session session = new Session();
        TodoListService listService = new TodoListService(lists, tasks, session);
        TaskService taskService = new TaskService(tasks, lists, session, Clock.systemUTC());
        rejected("create list without login", () -> listService.createList("Home"));
        rejected("show lists without login", listService::getLists);
        rejected("delete list without login", () -> listService.deleteList(1));
        rejected("add task without login", () -> taskService.addTask(1, "Buy bread", Priority.LOW, ""));
        rejected("show tasks without login", () -> taskService.getTasks(1));
        rejected("edit task without login", () -> taskService.editTask(1, "Buy milk", null, null));
        rejected("change status without login", () -> taskService.changeStatus(1, TaskStatus.DONE));
        rejected("delete task without login", () -> taskService.deleteTask(1));
        rejected("show overdue tasks without login", taskService::getOverdueTasks);
    }

    private static void emptyResultIsNotAnError() {
        check("unknown username gives empty",
                new InMemoryUserRepository().findByUsername(new Username("nobody")).isEmpty());
        check("unknown list id gives empty", new InMemoryTodoListRepository().findById(1).isEmpty());
        check("user without lists gives empty", new InMemoryTodoListRepository().findByOwnerId(1).isEmpty());
        check("unknown task id gives empty", new InMemoryTaskRepository().findById(1).isEmpty());
        check("list without tasks gives empty", new InMemoryTaskRepository().findByListId(1).isEmpty());
    }

    private static void dataAccessErrorIsNotAnEmptyResult() {
        Session session = new Session();
        session.start(new User(1, new Username("ali"), "hash"));
        TodoListService service = new TodoListService(new BrokenListRepository(), new InMemoryTaskRepository(), session);
        try {
            service.getLists();
            check("data access error reaches the caller", false);
        } catch (DataAccessException e) {
            check("data access error reaches the caller", true);
        }
    }

    private static void rejected(String name, Runnable action) {
        try {
            action.run();
            check(name + " is rejected", false);
        } catch (AppException e) {
            check(name + " is rejected", e.getMessage().equals("ابتدا وارد حساب خود شوید."));
        }
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (!ok) {
            failed++;
        }
    }

    /** A repository whose storage is not available. */
    private static class BrokenListRepository implements TodoListRepository {

        @Override
        public long nextId() {
            throw unavailable();
        }

        @Override
        public void save(TodoList list) {
            throw unavailable();
        }

        @Override
        public Optional<TodoList> findById(long id) {
            throw unavailable();
        }

        @Override
        public List<TodoList> findByOwnerId(long ownerId) {
            throw unavailable();
        }

        @Override
        public void deleteById(long id) {
            throw unavailable();
        }

        private DataAccessException unavailable() {
            return new DataAccessException("دسترسی به داده‌ها ممکن نیست.");
        }
    }
}
