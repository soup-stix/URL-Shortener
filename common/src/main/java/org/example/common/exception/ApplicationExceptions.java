package org.example.common.exception;

public class ApplicationExceptions extends RuntimeException {

    public ApplicationExceptions(String message) {
        super(message);
    }

    public ApplicationExceptions(String message, Throwable cause) {
        super(message, cause);
    }
}
