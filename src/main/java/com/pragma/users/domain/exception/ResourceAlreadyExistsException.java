package com.pragma.users.domain.exception;

public abstract class ResourceAlreadyExistsException extends RuntimeException {

    protected ResourceAlreadyExistsException(String message) {
        super(message);
    }
}