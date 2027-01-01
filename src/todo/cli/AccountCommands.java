package todo.cli;

import java.util.List;
import todo.model.User;
import todo.service.AuthService;

/** Menu options of stories 1 to 3. */
public class AccountCommands {

    private final AuthService auth;
    private final Console console;

    public AccountCommands(AuthService auth, Console console) {
        this.auth = auth;
        this.console = console;
    }

    public List<MenuItem> items() {
        return List.of(
                new MenuItem(1, "ثبت‌نام", false, this::register),
                new MenuItem(2, "ورود", false, this::login),
                new MenuItem(3, "خروج از حساب", true, this::logout));
    }

    private void register() {
        String username = console.ask("نام کاربری: ");
        String password = console.ask("رمز عبور (دست‌کم ۸ نویسه): ");
        auth.register(username, password);
        console.print("حساب ساخته شد. اکنون می‌توانید وارد شوید.");
    }

    private void login() {
        String username = console.ask("نام کاربری: ");
        String password = console.ask("رمز عبور: ");
        User user = auth.login(username, password);
        console.print("خوش آمدید، " + user.getUsername().value() + ".");
    }

    private void logout() {
        auth.logout();
        console.print("از حساب خارج شدید.");
    }
}
