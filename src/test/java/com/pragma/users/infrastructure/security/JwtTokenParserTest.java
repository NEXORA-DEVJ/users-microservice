package com.pragma.users.infrastructure.security;

import com.pragma.users.domain.model.RoleName;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtTokenParserTest {

    private static final String SECRET = "8avspe3j/uXV/QE0ccnNZdLV6t+jXvKsD1Wozb8nJyw=";
    private static final String OTHER_SECRET = "Zm9vYmFyZm9vYmFyZm9vYmFyZm9vYmFyZm9vYmFyMTI=";
    private static final String MALFORMED_TOKEN = "not.a.jwt";
    private static final Long USER_ID = 7L;
    private static final long ONE_HOUR_SECONDS = 3600L;
    private static final long ONE_MINUTE_SECONDS = 60L;

    private final SecretKey signingKey = buildKey(SECRET);
    private final JwtTokenParser jwtTokenParser = new JwtTokenParser(signingKey);

    @Test
    void shouldReturnAuthenticationWithUserIdAndRoleWhenTokenIsValid() {

        String token = buildToken(signingKey, Instant.now().plusSeconds(ONE_HOUR_SECONDS));

        Optional<Authentication> result = jwtTokenParser.parse(token);

        assertTrue(result.isPresent());
        assertEquals(USER_ID, result.get().getPrincipal());
        assertTrue(result.get().getAuthorities()
                .contains(new SimpleGrantedAuthority(SecurityConstants.ROLE_PREFIX + RoleName.OWNER.name())));
    }

    @Test
    void shouldReturnEmptyWhenTokenIsSignedWithAnotherKey() {

        String token = buildToken(buildKey(OTHER_SECRET), Instant.now().plusSeconds(ONE_HOUR_SECONDS));

        assertTrue(jwtTokenParser.parse(token).isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenTokenIsExpired() {

        String token = buildToken(signingKey, Instant.now().minusSeconds(ONE_MINUTE_SECONDS));

        assertTrue(jwtTokenParser.parse(token).isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenTokenIsMalformed() {

        assertTrue(jwtTokenParser.parse(MALFORMED_TOKEN).isEmpty());
    }

    private String buildToken(SecretKey key, Instant expiration) {

        return Jwts.builder()
                .subject(String.valueOf(USER_ID))
                .claim(SecurityConstants.ROLE_CLAIM, RoleName.OWNER.name())
                .claim(Claims.EXPIRATION, expiration.getEpochSecond())
                .signWith(key)
                .compact();
    }

    private static SecretKey buildKey(String secret) {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }
}