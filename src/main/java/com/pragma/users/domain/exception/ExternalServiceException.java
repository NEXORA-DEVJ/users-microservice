package com.pragma.users.domain.exception;

public class ExternalServiceException extends RuntimeException {

    public ExternalServiceException(String message){

        super(message);
    }
}
