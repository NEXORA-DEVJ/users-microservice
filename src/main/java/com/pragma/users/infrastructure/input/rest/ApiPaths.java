package com.pragma.users.infrastructure.input.rest;

public final class ApiPaths {

    public static final String AUTH = "/api/v1/auth";
    public static final String LOGIN_SEGMENT = "/login";
    public static final String LOGIN = AUTH + LOGIN_SEGMENT;

    public static final String USERS = "/api/v1/users";
    public static final String OWNER_SEGMENT = "/owner";
    public static final String CREATE_OWNER = USERS + OWNER_SEGMENT;
    public static final String EMPLOYEE_SEGMENT = "/employee";
    public static final String CREATE_EMPLOYEE = USERS + EMPLOYEE_SEGMENT;
    public static final String CLIENT_SEGMENT = "/client";
    public static final String CREATE_CLIENT = USERS + CLIENT_SEGMENT;
    public static final String ID_SEGMENT = "/{id}";

    private ApiPaths() {
        throw new IllegalStateException("Utility class");
    }
}