package todo.model;

import java.time.LocalDate;
import java.util.Optional;

/** Entity: a piece of work that belongs to one list. */
public class Task {

    private final long id;
    private final long listId;
    private TaskTitle title;
    private Priority priority;
    private Deadline deadline; // null means "no deadline"
    private TaskStatus status = TaskStatus.NOT_DONE;

    public Task(long id, long listId, TaskTitle title, Priority priority, Deadline deadline) {
        this.id = id;
        this.listId = listId;
        this.title = title;
        this.priority = priority;
        this.deadline = deadline;
    }

    /** Replaces the editable values. Only a task that is not done can be edited. */
    public void edit(TaskTitle newTitle, Priority newPriority, Deadline newDeadline) {
        requireEditable();
        title = newTitle;
        priority = newPriority;
        deadline = newDeadline;
    }

    public void requireEditable() {
        if (isDone()) {
            throw new AppException("فقط کار انجام‌نشده قابل ویرایش است.");
        }
    }

    /** Changes the status. Asking for the current status is rejected. */
    public void changeStatus(TaskStatus newStatus) {
        if (status == newStatus) {
            throw new AppException("کار از قبل در وضعیت «" + newStatus.label() + "» است.");
        }
        status = newStatus;
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public boolean isOverdue(LocalDate today) {
        return !isDone() && deadline != null && deadline.isBefore(today);
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<Deadline> getDeadline() {
        return Optional.ofNullable(deadline);
    }

    public TaskStatus getStatus() {
        return status;
    }
}
