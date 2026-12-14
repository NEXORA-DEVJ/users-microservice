package com.pragma.users.infrastructure.security;

public final class SecurityConstants {

    public static final String ROLE_CLAIM = "role";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String ROLE_PREFIX = "ROLE_";
    public static final String AUTHENTICATION_REQUIRED_MESSAGE = "Authentication is required";
    public static final String ACCESS_DENIED_MESSAGE = "Access denied";

    private SecurityConstants() {
        throw new IllegalStateException("Utility class");
    }
}