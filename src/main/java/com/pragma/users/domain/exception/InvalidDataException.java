package com.pragma.users.domain.exception;

public abstract class InvalidDataException extends RuntimeException {

    protected InvalidDataException(String message) {
        super(message);
    }
}