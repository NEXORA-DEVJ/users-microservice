package com.pragma.users.domain.exception;

public abstract class InvalidDataException extends DomainException {

    protected InvalidDataException(String message) {
        super(message);
    }
}