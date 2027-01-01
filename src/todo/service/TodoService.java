package todo.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import todo.model.AppException;
import todo.model.Deadline;
import todo.model.ListName;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.model.TodoList;
import todo.model.User;
import todo.model.Username;

/** First version: all rules and all in-memory data are in this class. */
public class TodoService {

    private final Map<Username, User> users = new TreeMap<>(Comparator.comparing(Username::value));
    private final Map<Long, TodoList> lists = new TreeMap<>();
    private final Map<Long, Task> tasks = new TreeMap<>();
    private final Clock clock;
    private long lastUserId;
    private long lastListId;
    private long lastTaskId;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // ---- part 1: account ----

    public User register(String username, String password) {
        Username name = new Username(username);
        if (password == null || password.isEmpty()) {
            throw new AppException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < 8) {
            throw new AppException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
        if (users.containsKey(name)) {
            throw new AppException("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = new User(++lastUserId, name, hash(password));
        users.put(name, user);
        return user;
    }

    public User login(String username, String password) {
        User user = users.get(new Username(username));
        if (user == null || !matches(password, user.getPasswordHash())) {
            throw new AppException("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        requireUserId();
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    private long requireUserId() {
        if (currentUser == null) {
            throw new AppException("ابتدا وارد حساب خود شوید.");
        }
        return currentUser.getId();
    }

    private String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return encoder.encodeToString(salt) + ":" + encoder.encodeToString(derive(password, salt));
    }

    private boolean matches(String password, String storedHash) {
        String[] parts = storedHash.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, derive(password, salt));
    }

    private byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 100_000, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---- part 2: lists ----

    public TodoList createList(String name) {
        long userId = requireUserId();
        ListName listName = new ListName(name);
        for (TodoList list : getLists()) {
            if (list.getName().equals(listName)) {
                throw new AppException("فهرستی با این نام دارید.");
            }
        }
        TodoList list = new TodoList(++lastListId, userId, listName);
        lists.put(list.getId(), list);
        return list;
    }

    public List<TodoList> getLists() {
        long userId = requireUserId();
        return lists.values().stream().filter(list -> list.isOwnedBy(userId)).toList();
    }

    public long countRemaining(long listId) {
        return getTasks(listId).stream().filter(task -> !task.isDone()).count();
    }

    public TodoList getList(long listId) {
        long userId = requireUserId();
        TodoList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(userId)) {
            throw new AppException("مورد یافت نشد");
        }
        return list;
    }

    public void deleteList(long listId) {
        getList(listId);
        if (!getTasks(listId).isEmpty()) {
            throw new AppException("فهرست خالی نیست؛ فقط فهرست خالی قابل حذف است.");
        }
        lists.remove(listId);
    }

    // ---- part 3: tasks ----

    public Task addTask(long listId, String title, Priority priority, String deadline) {
        getList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        Deadline taskDeadline = deadline.isEmpty() ? null : Deadline.parse(deadline, today());
        Task task = new Task(++lastTaskId, listId, taskTitle, priority, taskDeadline);
        tasks.put(task.getId(), task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        getList(listId);
        return tasks.values().stream().filter(task -> task.getListId() == listId).toList();
    }

    public Task getTask(long taskId) {
        requireUserId();
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new AppException("مورد یافت نشد");
        }
        getList(task.getListId());
        return task;
    }

    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.requireEditable();
        return task;
    }

    /** Null title, priority or deadline means "keep"; an empty deadline means "remove". */
    public void editTask(long taskId, String title, Priority priority, String deadline) {
        Task task = getEditableTask(taskId);
        TaskTitle newTitle = title == null ? task.getTitle() : new TaskTitle(title);
        Priority newPriority = priority == null ? task.getPriority() : priority;
        Deadline newDeadline;
        if (deadline == null) {
            newDeadline = task.getDeadline().orElse(null);
        } else if (deadline.isEmpty()) {
            newDeadline = null;
        } else {
            newDeadline = Deadline.parse(deadline, today());
        }
        task.edit(newTitle, newPriority, newDeadline);
    }

    public void changeStatus(long taskId, TaskStatus status) {
        getTask(taskId).changeStatus(status);
    }

    public void deleteTask(long taskId) {
        getTask(taskId);
        tasks.remove(taskId);
    }

    public List<Task> getOverdueTasks() {
        List<Task> result = new ArrayList<>();
        for (TodoList list : getLists()) {
            for (Task task : getTasks(list.getId())) {
                if (task.isOverdue(today())) {
                    result.add(task);
                }
            }
        }
        result.sort(Comparator.comparing((Task task) -> task.getDeadline().orElseThrow().date())
                .thenComparing(Task::getId));
        return result;
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
