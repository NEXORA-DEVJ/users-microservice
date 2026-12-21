package com.pragma.users.domain.util;

public final class DomainMessages {

    public static final String PASSWORD_INVALID_CHARACTERS =
            "Password can only contain letters without accents, numbers and standard symbols";
    public static final String BIRTH_DATE_IN_FUTURE = "Birth date cannot be in the future";
    public static final String EMAIL_INVALID_FORMAT = "Email format is invalid";
    public static final String EMAIL_ALREADY_EXISTS = "A user with this email already exists";
    public static final String DOCUMENT_NUMBER_ALREADY_EXISTS = "A user with this document number already exists";
    public static final String NOT_RESTAURANT_OWNER = "Only the owner of the restaurant can create its employees";
    public static final String INVALID_CREDENTIALS = "Credenciales inválidas";

    private static final String REQUIRED_FIELD = "%s is required";
    private static final String MAX_LENGTH_EXCEEDED = "%s must have at most %d characters";
    private static final String ONLY_DIGITS = "%s must contain only digits";
    private static final String INVALID_PHONE = "%s must have at most %d characters, digits only and optional leading '+'";
    private static final String UNDERAGE = "Owner must be at least %d years old";
    private static final String NULL_DATA = "%s data must not be null";
    private static final String INVALID_ID = "%s id must be a positive number";
    private static final String NOT_FOUND_BY_ID = "%s with id %d was not found";
    private static final String ROLE_NOT_FOUND = "Role %s was not found";

    private DomainMessages() {
        throw new IllegalStateException("Utility class");
    }

    public static String requiredField(FieldName field) {
        return String.format(REQUIRED_FIELD, field.getLabel());
    }

    public static String maxLengthExceeded(FieldName field, int maxLength) {
        return String.format(MAX_LENGTH_EXCEEDED, field.getLabel(), maxLength);
    }

    public static String onlyDigits(FieldName field) {
        return String.format(ONLY_DIGITS, field.getLabel());
    }

    public static String invalidPhone(int maxLength) {
        return String.format(INVALID_PHONE, FieldName.PHONE.getLabel(), maxLength);
    }

    public static String underage(int legalAge) {
        return String.format(UNDERAGE, legalAge);
    }

    public static String nullData(ResourceName resource) {
        return String.format(NULL_DATA, resource.getLabel());
    }

    public static String invalidId(ResourceName resource) {
        return String.format(INVALID_ID, resource.getLabel());
    }

    public static String notFoundById(ResourceName resource, Long id) {
        return String.format(NOT_FOUND_BY_ID, resource.getLabel(), id);
    }

    public static String roleNotFound(String roleName) {
        return String.format(ROLE_NOT_FOUND, roleName);
    }
}