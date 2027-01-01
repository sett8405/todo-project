package todo.service;

import todo.model.AppException;
import todo.model.User;

/** Remembers the logged-in user while the program is running. */
public class Session implements CurrentUser {

    private User user;

    public void start(User newUser) {
        user = newUser;
    }

    public void end() {
        user = null;
    }

    public boolean isActive() {
        return user != null;
    }

    @Override
    public long requireId() {
        if (user == null) {
            throw new AppException("ابتدا وارد حساب خود شوید.");
        }
        return user.getId();
    }
}
