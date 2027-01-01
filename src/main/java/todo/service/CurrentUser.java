package todo.service;

import todo.model.User;

public interface CurrentUser {

    User requireUser();
}
