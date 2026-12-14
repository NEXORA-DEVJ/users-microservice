package com.pragma.users.infrastructure.output.jwt;

import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.infrastructure.security.SecurityConstants;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;

@Component
public class JwtTokenProviderAdapter implements ITokenProviderPort {

    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtTokenProviderAdapter(@Value("${jwt.secret}") String secret,
                                   @Value("${jwt.expiration-ms}") long expirationMillis) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMillis = expirationMillis;
    }

    @Override
    public String generateToken(User user) {

        Instant issuedAt = Instant.now();
        Instant expiration = issuedAt.plusMillis(expirationMillis);

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(SecurityConstants.ROLE_CLAIM, user.getRole().getName())
                .claim(Claims.ISSUED_AT, issuedAt.getEpochSecond())
                .claim(Claims.EXPIRATION, expiration.getEpochSecond())
                .signWith(signingKey)
                .compact();
    }
}