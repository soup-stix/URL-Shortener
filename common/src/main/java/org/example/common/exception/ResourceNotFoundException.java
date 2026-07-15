package org.example.common.exception;

public class ResourceNotFoundException extends ApplicationExceptions {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
