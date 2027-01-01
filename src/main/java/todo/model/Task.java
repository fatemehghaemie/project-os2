package todo.model;

import java.time.LocalDate;
import java.util.Optional;

public record Task(long id, long listId, TaskTitle title, Priority priority,
                   Optional<Deadline> deadline, TaskStatus status) {

    public static Task create(long id, long listId, TaskTitle title, Priority priority,
                              Optional<Deadline> deadline) {
        return new Task(id, listId, title, priority, deadline, TaskStatus.NOT_DONE);
    }

    public void requireEditable() {
        if (isDone()) {
            throw new BusinessRuleException("Only a task that is not done can be edited.");
        }
    }

    public Task edit(TaskTitle newTitle, Priority newPriority, Optional<Deadline> newDeadline) {
        requireEditable();
        return new Task(id, listId, newTitle, newPriority, newDeadline, status);
    }

    public Task changeStatus(TaskStatus newStatus) {
        if (newStatus == status) {
            throw new BusinessRuleException("Task status is already '" + status.label() + "'.");
        }
        return new Task(id, listId, title, priority, deadline, newStatus);
    }

    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    public boolean isOverdue(LocalDate today) {
        return !isDone() && deadline.isPresent() && deadline.get().isBefore(today);
    }
}
