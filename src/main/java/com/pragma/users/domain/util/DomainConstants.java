package com.pragma.users.domain.util;

public final class DomainConstants {

    public static final int LEGAL_AGE_YEARS = 18;
    public static final int MAX_PHONE_LENGTH = 13;
    public static final String NUMERIC_REGEX = "^[0-9]+$";
    public static final String PHONE_REGEX = "^\\+?[0-9]+$";
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String TIME_ZONE_ID = "America/Bogota";
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DOCUMENT_LENGTH = 30;
    public static final int MAX_EMAIL_LENGTH = 150;
    public static final int MAX_PASSWORD_LENGTH = 64;
    public static final String PASSWORD_REGEX = "^[\\x20-\\x7E]+$";
    public static final String NOT_RESTAURANT_OWNER_MESSAGE = "Only the owner of the restaurant can create its employees";
    public static final String INVALID_CREDENTIALS_MESSAGE = "Credenciales inválidas";

    private DomainConstants(){
        throw new IllegalStateException("Utility class");
    }
}