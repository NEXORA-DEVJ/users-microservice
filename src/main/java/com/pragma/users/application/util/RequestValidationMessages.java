package com.pragma.users.application.util;

public final class RequestValidationMessages {

    private static final String REQUIRED_SUFFIX = " is required";

    public static final String FIRST_NAME_REQUIRED = "First name" + REQUIRED_SUFFIX;
    public static final String LAST_NAME_REQUIRED = "Last name" + REQUIRED_SUFFIX;
    public static final String DOCUMENT_NUMBER_REQUIRED = "Document number" + REQUIRED_SUFFIX;
    public static final String PHONE_REQUIRED = "Phone" + REQUIRED_SUFFIX;
    public static final String BIRTH_DATE_REQUIRED = "Birth date" + REQUIRED_SUFFIX;
    public static final String EMAIL_REQUIRED = "Email" + REQUIRED_SUFFIX;
    public static final String PASSWORD_REQUIRED = "Password" + REQUIRED_SUFFIX;
    public static final String RESTAURANT_ID_REQUIRED = "Restaurant id" + REQUIRED_SUFFIX;

    private RequestValidationMessages() {
        throw new IllegalStateException("Utility class");
    }
}