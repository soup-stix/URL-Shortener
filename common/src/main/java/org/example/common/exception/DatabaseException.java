package org.example.common.exception;

public class DatabaseException extends ApplicationExceptions {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
