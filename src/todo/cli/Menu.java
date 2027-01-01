package todo.cli;

import java.util.List;
import todo.model.AppException;
import todo.service.AuthService;

/** Shows the options and runs the chosen one until the user exits. */
public class Menu {

    private final List<MenuItem> items;
    private final AuthService auth;
    private final Console console;

    public Menu(List<MenuItem> items, AuthService auth, Console console) {
        this.items = items;
        this.auth = auth;
        this.console = console;
    }

    public void run() {
        console.print("برنامه مدیریت کارهای روزانه");
        while (true) {
            showItems();
            String choice = console.ask("شماره گزینه: ");
            if (choice == null || choice.strip().equals("0")) {
                console.print("پایان برنامه.");
                return;
            }
            try {
                findItem(choice.strip()).action().run();
            } catch (AppException e) {
                console.print("خطا: " + e.getMessage());
            }
        }
    }

    private void showItems() {
        console.print("");
        for (MenuItem item : items) {
            if (item.needsLogin() == auth.isLoggedIn()) {
                console.print(item.number() + ") " + item.title());
            }
        }
        console.print("0) پایان برنامه");
    }

    private MenuItem findItem(String choice) {
        MenuItem item = items.stream()
                .filter(candidate -> String.valueOf(candidate.number()).equals(choice))
                .findFirst()
                .orElseThrow(() -> new AppException("گزینه نامعتبر است."));
        if (item.needsLogin() && !auth.isLoggedIn()) {
            throw new AppException("ابتدا وارد حساب خود شوید.");
        }
        if (!item.needsLogin() && auth.isLoggedIn()) {
            throw new AppException("ابتدا از حساب خود خارج شوید.");
        }
        return item;
    }
}
