package todo.model;

/** Value object: a login name without leading or trailing spaces. */
public record Username(String value) {

    public Username {
        value = value == null ? "" : value.strip();
        if (value.isEmpty()) {
            throw new AppException("نام کاربری الزامی است.");
        }
    }
}
