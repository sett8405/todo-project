package todo.app;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import todo.cli.AccountCommands;
import todo.cli.Console;
import todo.cli.ListCommands;
import todo.cli.Menu;
import todo.cli.MenuItem;
import todo.cli.TaskCommands;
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

/** Starts the program. This is the only class that chooses the concrete implementations. */
public class Main {

    public static void main(String[] args) {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        run(in, out, Clock.systemDefaultZone());
    }

    public static void run(BufferedReader in, PrintStream out, Clock clock) {
        UserRepository users = new InMemoryUserRepository();
        TodoListRepository lists = new InMemoryTodoListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();

        Session session = new Session();
        AuthService authService = new AuthService(users, new Pbkdf2PasswordHasher(), session);
        TodoListService listService = new TodoListService(lists, tasks, session);
        TaskService taskService = new TaskService(tasks, lists, session, clock);

        Console console = new Console(in, out);
        List<MenuItem> items = new ArrayList<>();
        items.addAll(new AccountCommands(authService, console).items());
        items.addAll(new ListCommands(listService, console).items());
        items.addAll(new TaskCommands(taskService, listService, console).items());
        new Menu(items, authService, console).run();
    }
}
