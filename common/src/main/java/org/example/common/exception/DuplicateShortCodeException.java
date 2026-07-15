package org.example.common.exception;


public class DuplicateShortCodeException extends ApplicationExceptions {

    public DuplicateShortCodeException(String message) {
        super(message);
    }

    public DuplicateShortCodeException(String message, Throwable cause) {
        super(message, cause);
    }
}
