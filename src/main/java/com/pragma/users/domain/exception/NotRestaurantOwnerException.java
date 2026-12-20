package com.pragma.users.domain.exception;

public class NotRestaurantOwnerException extends ForbiddenOperationException {

    public NotRestaurantOwnerException(String message) {
        super(message);
    }
}