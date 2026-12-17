package com.pragma.users.infrastructure.exceptionhandler;

import com.pragma.users.domain.exception.ExternalServiceException;
import com.pragma.users.domain.exception.InvalidCredentialsException;
import com.pragma.users.domain.exception.InvalidUserDataException;
import com.pragma.users.domain.exception.NotRestaurantOwnerException;
import com.pragma.users.domain.exception.RestaurantNotFoundException;
import com.pragma.users.domain.exception.RoleNotFoundException;
import com.pragma.users.domain.exception.UnderageUserException;
import com.pragma.users.domain.exception.UserAlreadyExistsException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.domain.util.DomainConstants;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ControllerAdvisor {

    @ExceptionHandler({InvalidUserDataException.class, UnderageUserException.class})
    public ResponseEntity<ExceptionResponse> handleBadRequestDomainExceptions(RuntimeException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ExceptionResponse> handleUserAlreadyExistsException(UserAlreadyExistsException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleValidationException(MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return buildResponse(message, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponse> handleUnreadableMessageException() {

        return buildResponse("Malformed JSON request or invalid field format", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
            RoleNotFoundException.class,
            UserNotFoundException.class,
            RestaurantNotFoundException.class
    })
    public ResponseEntity<ExceptionResponse> handleNotFoundDomainExceptions(RuntimeException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ExceptionResponse> handleInvalidCredentialsException(InvalidCredentialsException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ExceptionResponse> handleTypeMismatchException() {

        return buildResponse("Invalid path or query parameter format", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotRestaurantOwnerException.class)
    public ResponseEntity<ExceptionResponse> handleNotRestaurantOwnerException(NotRestaurantOwnerException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ExceptionResponse> handleExternalServiceException(ExternalServiceException exception) {

        return buildResponse(exception.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
    }

    private ResponseEntity<ExceptionResponse> buildResponse(String message, HttpStatus status) {

        ExceptionResponse response = new ExceptionResponse(
                message,
                status.value(),
                LocalDateTime.now(ZoneId.of(DomainConstants.TIME_ZONE_ID))
        );

        return ResponseEntity.status(status).body(response);
    }
}