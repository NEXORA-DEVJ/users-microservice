package com.pragma.users.infrastructure.exceptionhandler;

public final class ExceptionResponseMessages {

    public static final String MALFORMED_REQUEST_BODY = "Malformed JSON request or invalid field format";
    public static final String INVALID_PARAMETER_FORMAT = "Invalid path or query parameter format";
    public static final String MISSING_REQUEST_PARAMETER = "Required request parameter '%s' is missing";
    public static final String METHOD_NOT_ALLOWED = "HTTP method %s is not supported for this endpoint";
    public static final String UNSUPPORTED_MEDIA_TYPE = "Content type is not supported, use application/json";
    public static final String RESOURCE_PATH_NOT_FOUND = "The requested path does not exist";
    public static final String DATA_INTEGRITY_VIOLATION = "The data conflicts with an existing record";
    public static final String UNEXPECTED_ERROR = "An unexpected error occurred, please try again later";
    public static final String FIELD_ERROR_FORMAT = "%s: %s";
    public static final String FIELD_ERROR_SEPARATOR = "; ";

    private ExceptionResponseMessages() {
        throw new IllegalStateException("Utility class");
    }
}