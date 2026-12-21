package com.pragma.users.domain.exception;

public class UserAlreadyExistsException extends ResourceAlreadyExistsException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}