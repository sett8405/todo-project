package todo.service;

import todo.model.TodoList;

/** A list together with the number of its tasks that are not done. */
public record ListSummary(TodoList list, long remainingTasks) {
}
