package com.pragma.users.domain.exception;

public class UnderageUserException extends InvalidDataException {

    public UnderageUserException(String message) {
        super(message);
    }
}