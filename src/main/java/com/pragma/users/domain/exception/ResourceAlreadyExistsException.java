package com.pragma.users.domain.exception;

public abstract class ResourceAlreadyExistsException extends DomainException {

    protected ResourceAlreadyExistsException(String message) {
        super(message);
    }
}