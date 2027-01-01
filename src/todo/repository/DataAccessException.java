package todo.repository;

import todo.model.AppException;

/** The data could not be read or written. This is different from "nothing was found". */
public class DataAccessException extends AppException {

    public DataAccessException(String message) {
        super(message);
    }
}
