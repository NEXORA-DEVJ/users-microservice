package com.pragma.users.domain.exception;

public abstract class ForbiddenOperationException extends RuntimeException {

    protected ForbiddenOperationException(String message) {
        super(message);
    }
}