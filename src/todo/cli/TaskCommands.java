package todo.cli;

import java.util.List;
import todo.model.AppException;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.service.OverdueTask;
import todo.service.TaskService;
import todo.service.TodoListService;

/** Menu options of stories 7 to 12. */
public class TaskCommands {

    private final TaskService tasks;
    private final TodoListService lists;
    private final Console console;

    public TaskCommands(TaskService tasks, TodoListService lists, Console console) {
        this.tasks = tasks;
        this.lists = lists;
        this.console = console;
    }

    public List<MenuItem> items() {
        return List.of(
                new MenuItem(7, "افزودن کار", true, this::addTask),
                new MenuItem(8, "مشاهده کارهای یک فهرست", true, this::showTasks),
                new MenuItem(9, "ویرایش کار", true, this::editTask),
                new MenuItem(10, "تغییر وضعیت کار", true, this::changeStatus),
                new MenuItem(11, "حذف کار", true, this::deleteTask),
                new MenuItem(12, "مشاهده کارهای عقب‌افتاده", true, this::showOverdueTasks));
    }

    private void addTask() {
        long listId = console.askId("شناسه فهرست: ");
        lists.getList(listId);
        String title = console.ask("عنوان: ");
        Priority priority = toPriority(console.ask("اولویت (1 کم، 2 متوسط، 3 زیاد): "));
        String deadline = console.ask("مهلت به میلادی yyyy-MM-dd (خالی = بدون مهلت): ");
        Task task = tasks.addTask(listId, title, priority, deadline == null ? "" : deadline.strip());
        console.print("کار با شناسه " + task.getId() + " اضافه شد.");
    }

    private void showTasks() {
        List<Task> found = tasks.getTasks(console.askId("شناسه فهرست: "));
        if (found.isEmpty()) {
            console.print("این فهرست خالی است.");
        }
        for (Task task : found) {
            console.print(describe(task));
        }
    }

    private void editTask() {
        long taskId = console.askId("شناسه کار: ");
        console.print(describe(tasks.getEditableTask(taskId)));
        console.print("برای حفظ مقدار فعلی، Enter بزنید.");
        String title = emptyToNull(console.ask("عنوان جدید: "));
        String priorityText = emptyToNull(console.ask("اولویت جدید (1 کم، 2 متوسط، 3 زیاد): "));
        String deadline = emptyToNull(console.ask("مهلت جدید yyyy-MM-dd (- = حذف مهلت): "));
        if (title == null && priorityText == null && deadline == null) {
            console.print("تغییری داده نشد.");
            return;
        }
        Priority priority = priorityText == null ? null : toPriority(priorityText);
        if (deadline != null && deadline.strip().equals("-")) {
            deadline = "";
        }
        tasks.editTask(taskId, title, priority, deadline);
        console.print("کار ویرایش شد.");
    }

    private void changeStatus() {
        long taskId = console.askId("شناسه کار: ");
        console.print(describe(tasks.getTask(taskId)));
        TaskStatus status = toStatus(console.ask("وضعیت جدید (1 انجام‌شده، 2 انجام‌نشده): "));
        tasks.changeStatus(taskId, status);
        console.print("وضعیت کار به «" + status.label() + "» تغییر کرد.");
    }

    private void deleteTask() {
        long taskId = console.askId("شناسه کار: ");
        console.print(describe(tasks.getTask(taskId)));
        String answer = console.ask("این کار حذف شود؟ (y = بله، هر چیز دیگر = انصراف): ");
        if (answer == null || !answer.strip().equalsIgnoreCase("y")) {
            console.print("حذف لغو شد.");
            return;
        }
        tasks.deleteTask(taskId);
        console.print("کار حذف شد.");
    }

    private void showOverdueTasks() {
        List<OverdueTask> overdue = tasks.getOverdueTasks();
        if (overdue.isEmpty()) {
            console.print("کار عقب‌افتاده‌ای ندارید.");
        }
        for (OverdueTask item : overdue) {
            console.print("فهرست: " + item.listName().value() + " | " + describe(item.task()));
        }
    }

    private String describe(Task task) {
        return "شناسه: " + task.getId()
                + " | عنوان: " + task.getTitle().value()
                + " | اولویت: " + task.getPriority().label()
                + " | مهلت: " + task.getDeadline().map(d -> d.date().toString()).orElse("بدون مهلت")
                + " | وضعیت: " + task.getStatus().label();
    }

    private Priority toPriority(String text) {
        return switch (String.valueOf(text).strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new AppException("اولویت باید 1، 2 یا 3 باشد.");
        };
    }

    private TaskStatus toStatus(String text) {
        return switch (String.valueOf(text).strip()) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.NOT_DONE;
            default -> throw new AppException("وضعیت نامعتبر است.");
        };
    }

    private String emptyToNull(String text) {
        return text == null || text.isEmpty() ? null : text;
    }
}
