package todo.service;

import todo.model.AppException;
import todo.model.User;
import todo.model.Username;
import todo.repository.UserRepository;

/** Stories 1 to 3: register, login and logout. */
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Session session;

    public AuthService(UserRepository users, PasswordHasher hasher, Session session) {
        this.users = users;
        this.hasher = hasher;
        this.session = session;
    }

    public User register(String username, String password) {
        Username name = new Username(username);
        if (password == null || password.isEmpty()) {
            throw new AppException("رمز عبور الزامی است.");
        }
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new AppException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
        if (users.findByUsername(name).isPresent()) {
            throw new AppException("این نام کاربری قبلاً ثبت شده است.");
        }
        User user = new User(users.nextId(), name, hasher.hash(password));
        users.save(user);
        return user;
    }

    public User login(String username, String password) {
        User user = users.findByUsername(new Username(username))
                .filter(found -> hasher.matches(password, found.getPasswordHash()))
                .orElseThrow(() -> new AppException("نام کاربری یا رمز عبور نادرست است."));
        session.start(user);
        return user;
    }

    public void logout() {
        session.requireId();
        session.end();
    }

    public boolean isLoggedIn() {
        return session.isActive();
    }
}
