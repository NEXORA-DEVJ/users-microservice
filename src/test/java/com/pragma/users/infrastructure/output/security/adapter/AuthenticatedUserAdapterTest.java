package com.pragma.users.infrastructure.output.security.adapter;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthenticatedUserAdapterTest {

    private static final Long USER_ID = 7L;

    private final AuthenticatedUserAdapter authenticatedUserAdapter = new AuthenticatedUserAdapter();

    @AfterEach
    void clearSecurityContext() {

        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnUserIdFromSecurityContext() {

        SecurityContextHolder.getContext()
                .setAuthentication(new UsernamePasswordAuthenticationToken(USER_ID, null, List.of()));

        Long result = authenticatedUserAdapter.getAuthenticatedUserId();

        assertEquals(USER_ID, result);
    }
}