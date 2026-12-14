package com.pragma.users.infrastructure.output.jwt;

import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.RoleName;
import com.pragma.users.domain.model.User;
import com.pragma.users.infrastructure.security.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenProviderAdapterTest {

    private static final String SECRET = "8avspe3j/uXV/QE0ccnNZdLV6t+jXvKsD1Wozb8nJyw=";
    private static final String OTHER_SECRET = "Zm9vYmFyZm9vYmFyZm9vYmFyZm9vYmFyZm9vYmFyMTI=";
    private static final long EXPIRATION_MILLIS = 3600000L;
    private static final Long USER_ID = 7L;
    private static final Long ROLE_ID = 2L;

    private final JwtTokenProviderAdapter jwtTokenProviderAdapter =
            new JwtTokenProviderAdapter(buildKey(SECRET), EXPIRATION_MILLIS);

    @Test
    void shouldGenerateSignedTokenWithUserIdRoleAndExpiration() {

        String token = jwtTokenProviderAdapter.generateToken(buildOwner());

        Claims claims = Jwts.parser()
                .verifyWith(buildKey(SECRET))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Instant issuedAt = claims.getIssuedAt().toInstant();
        Instant expiration = claims.getExpiration().toInstant();

        assertEquals(String.valueOf(USER_ID), claims.getSubject());
        assertEquals(RoleName.OWNER.name(), claims.get(SecurityConstants.ROLE_CLAIM, String.class));
        assertEquals(Duration.ofMillis(EXPIRATION_MILLIS), Duration.between(issuedAt, expiration));
    }

    @Test
    void shouldRejectTokenWhenVerifiedWithAnotherKey() {

        String token = jwtTokenProviderAdapter.generateToken(buildOwner());
        JwtParser parserWithAnotherKey = Jwts.parser()
                .verifyWith(buildKey(OTHER_SECRET))
                .build();

        assertThrows(SignatureException.class, () -> parserWithAnotherKey.parseSignedClaims(token));
    }

    private User buildOwner() {

        User user = new User();
        user.setId(USER_ID);
        user.setRole(new Role(ROLE_ID, RoleName.OWNER.name(), RoleName.OWNER.getDescription()));
        return user;
    }

    private static SecretKey buildKey(String secret) {

        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}