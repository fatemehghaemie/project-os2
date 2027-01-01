package todo.service;

import todo.model.ListName;
import todo.model.Task;

public record OverdueTask(Task task, ListName listName) {
}
