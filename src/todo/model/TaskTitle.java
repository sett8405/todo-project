package todo.model;

/** Value object: a task title of 1 to 80 characters. */
public record TaskTitle(String value) {

    public static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = value == null ? "" : value.strip();
        int length = value.codePointCount(0, value.length());
        if (length < 1 || length > MAX_LENGTH) {
            throw new AppException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
    }
}
