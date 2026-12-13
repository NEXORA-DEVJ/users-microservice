package com.pragma.users.domain.util;

public final class DomainConstants {

    public static final String OWNER_ROLE_NAME = "OWNER";
    public static final String ADMIN_ROLE_NAME = "ADMIN";
    public static final int LEGAL_AGE_YEARS = 18;
    public static final int MAX_PHONE_LENGTH = 13;
    public static final String NUMERIC_REGEX = "^[0-9]+$";
    public static final String PHONE_REGEX = "^\\+?[0-9]+$";
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    public static final String TIME_ZONE_ID = "America/Bogota";
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DOCUMENT_LENGTH = 30;
    public static final int MAX_EMAIL_LENGTH = 150;
    public static final int MAX_PASSWORD_BYTES = 72;

    private DomainConstants(){
        throw new IllegalStateException("Utility class");
    }
}
