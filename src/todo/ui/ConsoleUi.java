package todo.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import todo.model.AppException;
import todo.model.Priority;
import todo.model.Task;
import todo.model.TaskStatus;
import todo.model.TodoList;
import todo.service.TodoService;

/** First version of the command line interface. Option numbers match the user story numbers. */
public class ConsoleUi {

    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleUi(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    public void run() {
        out.println("برنامه مدیریت کارهای روزانه");
        while (true) {
            printMenu();
            String choice = ask("شماره گزینه: ");
            if (choice == null || choice.strip().equals("0")) {
                out.println("پایان برنامه.");
                return;
            }
            try {
                handle(choice.strip());
            } catch (AppException e) {
                out.println("خطا: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        out.println();
        if (service.isLoggedIn()) {
            out.println("3) خروج از حساب");
            out.println("4) ایجاد فهرست");
            out.println("5) مشاهده فهرست‌ها");
            out.println("6) حذف فهرست");
            out.println("7) افزودن کار");
            out.println("8) مشاهده کارهای یک فهرست");
            out.println("9) ویرایش کار");
            out.println("10) تغییر وضعیت کار");
            out.println("11) حذف کار");
            out.println("12) مشاهده کارهای عقب‌افتاده");
        } else {
            out.println("1) ثبت‌نام");
            out.println("2) ورود");
        }
        out.println("0) پایان برنامه");
    }

    private void handle(String choice) {
        List<String> guestOptions = List.of("1", "2");
        List<String> userOptions = List.of("3", "4", "5", "6", "7", "8", "9", "10", "11", "12");
        if (guestOptions.contains(choice) && service.isLoggedIn()) {
            throw new AppException("ابتدا از حساب خود خارج شوید.");
        }
        if (userOptions.contains(choice) && !service.isLoggedIn()) {
            throw new AppException("ابتدا وارد حساب خود شوید.");
        }
        switch (choice) {
            case "1" -> register();
            case "2" -> login();
            case "3" -> logout();
            case "4" -> createList();
            case "5" -> showLists();
            case "6" -> deleteList();
            case "7" -> addTask();
            case "8" -> showTasks();
            case "9" -> editTask();
            case "10" -> changeStatus();
            case "11" -> deleteTask();
            case "12" -> showOverdueTasks();
            default -> throw new AppException("گزینه نامعتبر است.");
        }
    }

    private void register() {
        String username = ask("نام کاربری: ");
        String password = ask("رمز عبور (دست‌کم ۸ نویسه): ");
        service.register(username, password);
        out.println("حساب ساخته شد. اکنون می‌توانید وارد شوید.");
    }

    private void login() {
        String username = ask("نام کاربری: ");
        String password = ask("رمز عبور: ");
        out.println("خوش آمدید، " + service.login(username, password).getUsername().value() + ".");
    }

    private void logout() {
        service.logout();
        out.println("از حساب خارج شدید.");
    }

    private void createList() {
        TodoList list = service.createList(ask("نام فهرست: "));
        out.println("فهرست با شناسه " + list.getId() + " ساخته شد.");
    }

    private void showLists() {
        List<TodoList> lists = service.getLists();
        if (lists.isEmpty()) {
            out.println("هنوز فهرستی ندارید.");
        }
        for (TodoList list : lists) {
            out.println("شناسه: " + list.getId() + " | نام: " + list.getName().value()
                    + " | کارهای باقی‌مانده: " + service.countRemaining(list.getId()));
        }
    }

    private void deleteList() {
        service.deleteList(askId("شناسه فهرست: "));
        out.println("فهرست حذف شد.");
    }

    private void addTask() {
        long listId = askId("شناسه فهرست: ");
        service.getList(listId);
        String title = ask("عنوان: ");
        Priority priority = toPriority(ask("اولویت (1 کم، 2 متوسط، 3 زیاد): "));
        String deadline = ask("مهلت به میلادی yyyy-MM-dd (خالی = بدون مهلت): ");
        Task task = service.addTask(listId, title, priority, deadline == null ? "" : deadline.strip());
        out.println("کار با شناسه " + task.getId() + " اضافه شد.");
    }

    private void showTasks() {
        List<Task> tasks = service.getTasks(askId("شناسه فهرست: "));
        if (tasks.isEmpty()) {
            out.println("این فهرست خالی است.");
        }
        for (Task task : tasks) {
            out.println(describe(task));
        }
    }

    private void editTask() {
        long taskId = askId("شناسه کار: ");
        out.println(describe(service.getEditableTask(taskId)));
        out.println("برای حفظ مقدار فعلی، Enter بزنید.");
        String title = emptyToNull(ask("عنوان جدید: "));
        String priorityText = emptyToNull(ask("اولویت جدید (1 کم، 2 متوسط، 3 زیاد): "));
        String deadline = emptyToNull(ask("مهلت جدید yyyy-MM-dd (- = حذف مهلت): "));
        if (title == null && priorityText == null && deadline == null) {
            out.println("تغییری داده نشد.");
            return;
        }
        Priority priority = priorityText == null ? null : toPriority(priorityText);
        if (deadline != null && deadline.strip().equals("-")) {
            deadline = "";
        }
        service.editTask(taskId, title, priority, deadline);
        out.println("کار ویرایش شد.");
    }

    private void changeStatus() {
        long taskId = askId("شناسه کار: ");
        out.println(describe(service.getTask(taskId)));
        TaskStatus status = switch (String.valueOf(ask("وضعیت جدید (1 انجام‌شده، 2 انجام‌نشده): ")).strip()) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.NOT_DONE;
            default -> throw new AppException("وضعیت نامعتبر است.");
        };
        service.changeStatus(taskId, status);
        out.println("وضعیت کار به «" + status.label() + "» تغییر کرد.");
    }

    private void deleteTask() {
        long taskId = askId("شناسه کار: ");
        out.println(describe(service.getTask(taskId)));
        String answer = ask("این کار حذف شود؟ (y = بله، هر چیز دیگر = انصراف): ");
        if (answer == null || !answer.strip().equalsIgnoreCase("y")) {
            out.println("حذف لغو شد.");
            return;
        }
        service.deleteTask(taskId);
        out.println("کار حذف شد.");
    }

    private void showOverdueTasks() {
        List<Task> tasks = service.getOverdueTasks();
        if (tasks.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای ندارید.");
        }
        for (Task task : tasks) {
            out.println("فهرست: " + service.getList(task.getListId()).getName().value() + " | " + describe(task));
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
        return switch (text == null ? "" : text.strip()) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new AppException("اولویت باید 1، 2 یا 3 باشد.");
        };
    }

    private String emptyToNull(String text) {
        return text == null || text.isEmpty() ? null : text;
    }

    private long askId(String prompt) {
        try {
            return Long.parseLong(String.valueOf(ask(prompt)).strip());
        } catch (NumberFormatException e) {
            throw new AppException("شناسه باید عدد باشد.");
        }
    }

    private String ask(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
