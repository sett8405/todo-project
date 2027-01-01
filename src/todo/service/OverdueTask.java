package todo.service;

import todo.model.ListName;
import todo.model.Task;

/** An overdue task together with the name of its list. */
public record OverdueTask(ListName listName, Task task) {
}
