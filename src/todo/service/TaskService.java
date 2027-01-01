package todo.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import todo.model.AppException;
import todo.model.Deadline;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.model.TaskTitle;
import todo.repository.TaskRepository;
import todo.repository.TodoListRepository;

/** Stories 7 to 12: add, show, edit, change status, delete and show overdue tasks. */
public class TaskService {

    private final TaskRepository tasks;
    private final TodoListRepository lists;
    private final CurrentUser currentUser;
    private final Clock clock;

    public TaskService(TaskRepository tasks, TodoListRepository lists, CurrentUser currentUser, Clock clock) {
        this.tasks = tasks;
        this.lists = lists;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    /** An empty deadline means "no deadline". */
    public Task addTask(long listId, String title, Priority priority, String deadline) {
        requireOwnList(listId);
        TaskTitle taskTitle = new TaskTitle(title);
        Deadline taskDeadline = parseDeadline(deadline);
        Task task = new Task(tasks.nextId(), listId, taskTitle, priority, taskDeadline);
        tasks.save(task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        requireOwnList(listId);
        return tasks.findByListId(listId);
    }

    /** Returns a task of the current user. A task of another user is reported as not found. */
    public Task getTask(long taskId) {
        currentUser.requireId();
        Task task = tasks.findById(taskId).orElseThrow(TaskService::notFound);
        requireOwnList(task.getListId());
        return task;
    }

    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.requireEditable();
        return task;
    }

    /**
     * Null title, priority or deadline means "keep"; an empty deadline means "remove".
     * All new values are checked before the task is changed.
     */
    public void editTask(long taskId, String title, Priority priority, String deadline) {
        Task task = getEditableTask(taskId);
        TaskTitle newTitle = title == null ? task.getTitle() : new TaskTitle(title);
        Priority newPriority = priority == null ? task.getPriority() : priority;
        Deadline newDeadline = deadline == null ? task.getDeadline().orElse(null) : parseDeadline(deadline);
        task.edit(newTitle, newPriority, newDeadline);
        tasks.save(task);
    }

    public void changeStatus(long taskId, TaskStatus status) {
        Task task = getTask(taskId);
        task.changeStatus(status);
        tasks.save(task);
    }

    public void deleteTask(long taskId) {
        getTask(taskId);
        tasks.deleteById(taskId);
    }

    /** Oldest deadline first; equal deadlines are ordered by task id. */
    public List<OverdueTask> getOverdueTasks() {
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwnerId(currentUser.requireId()).stream()
                .flatMap(list -> tasks.findByListId(list.getId()).stream()
                        .filter(task -> task.isOverdue(today))
                        .map(task -> new OverdueTask(list.getName(), task)))
                .sorted(Comparator
                        .comparing((OverdueTask item) -> item.task().getDeadline().orElseThrow().date())
                        .thenComparing(item -> item.task().getId()))
                .toList();
    }

    private void requireOwnList(long listId) {
        long userId = currentUser.requireId();
        lists.findById(listId)
                .filter(list -> list.isOwnedBy(userId))
                .orElseThrow(TaskService::notFound);
    }

    private Deadline parseDeadline(String text) {
        return text.isEmpty() ? null : Deadline.parse(text, LocalDate.now(clock));
    }

    private static AppException notFound() {
        return new AppException("مورد یافت نشد");
    }
}
