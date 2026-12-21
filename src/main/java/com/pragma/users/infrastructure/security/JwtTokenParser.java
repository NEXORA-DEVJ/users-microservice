package com.pragma.users.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenParser {

    private static final String REJECTED_TOKEN_LOG_MESSAGE = "Rejected JWT: {}";

    private final SecretKey jwtSigningKey;

    public Optional<Authentication> parse(String token) {

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(jwtSigningKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            return Optional.of(toAuthentication(claims));
        } catch (JwtException | IllegalArgumentException exception) {
            log.debug(REJECTED_TOKEN_LOG_MESSAGE, exception.getMessage());
            return Optional.empty();
        }
    }

    private Authentication toAuthentication(Claims claims) {

        Long userId = Long.valueOf(claims.getSubject());
        String role = claims.get(SecurityConstants.ROLE_CLAIM, String.class);
        List<SimpleGrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority(SecurityConstants.ROLE_PREFIX + role));

        return new UsernamePasswordAuthenticationToken(userId, null, authorities);
    }
}