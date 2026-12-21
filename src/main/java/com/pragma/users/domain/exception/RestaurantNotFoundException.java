package com.pragma.users.domain.exception;

public class RestaurantNotFoundException extends ResourceNotFoundException {

    public RestaurantNotFoundException(String message) {
        super(message);
    }
}