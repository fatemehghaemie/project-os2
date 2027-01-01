package todo.service;

import todo.model.TaskList;

public record ListSummary(TaskList list, long remainingTasks) {
}
