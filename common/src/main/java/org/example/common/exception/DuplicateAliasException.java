package org.example.common.exception;


public class DuplicateAliasException extends ApplicationExceptions {

    public DuplicateAliasException(String message) {
        super(message);
    }

    public DuplicateAliasException(String message, Throwable cause) {
        super(message, cause);
    }
}
