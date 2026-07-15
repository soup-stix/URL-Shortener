package org.example.common.exception;


public class InvalidTtlException extends ApplicationExceptions {

    public InvalidTtlException(String message) {
        super(message);
    }

    public InvalidTtlException(String message, Throwable cause) {
        super(message, cause);
    }
}
