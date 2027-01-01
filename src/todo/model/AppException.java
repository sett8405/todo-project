package todo.model;

/** An operation was rejected. The message is shown to the user. */
public class AppException extends RuntimeException {

    public AppException(String message) {
        super(message);
    }
}
