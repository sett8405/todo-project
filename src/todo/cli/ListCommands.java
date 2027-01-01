package todo.cli;

import java.util.List;
import todo.model.TodoList;
import todo.service.ListSummary;
import todo.service.TodoListService;

/** Menu options of stories 4 to 6. */
public class ListCommands {

    private final TodoListService lists;
    private final Console console;

    public ListCommands(TodoListService lists, Console console) {
        this.lists = lists;
        this.console = console;
    }

    public List<MenuItem> items() {
        return List.of(
                new MenuItem(4, "ایجاد فهرست", true, this::createList),
                new MenuItem(5, "مشاهده فهرست‌ها", true, this::showLists),
                new MenuItem(6, "حذف فهرست", true, this::deleteList));
    }

    private void createList() {
        TodoList list = lists.createList(console.ask("نام فهرست: "));
        console.print("فهرست با شناسه " + list.getId() + " ساخته شد.");
    }

    private void showLists() {
        List<ListSummary> summaries = lists.getLists();
        if (summaries.isEmpty()) {
            console.print("هنوز فهرستی ندارید.");
        }
        for (ListSummary summary : summaries) {
            console.print("شناسه: " + summary.list().getId()
                    + " | نام: " + summary.list().getName().value()
                    + " | کارهای باقی‌مانده: " + summary.remainingTasks());
        }
    }

    private void deleteList() {
        lists.deleteList(console.askId("شناسه فهرست: "));
        console.print("فهرست حذف شد.");
    }
}
