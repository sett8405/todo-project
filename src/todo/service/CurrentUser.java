package todo.service;

/** Tells a service who is logged in. */
public interface CurrentUser {

    /** Returns the id of the logged-in user, or throws AppException if nobody is logged in. */
    long requireId();
}
