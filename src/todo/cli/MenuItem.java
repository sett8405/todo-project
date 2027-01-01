package todo.cli;

/** One option of the menu. The number is the same as the user story number. */
public record MenuItem(int number, String title, boolean needsLogin, Runnable action) {
}
