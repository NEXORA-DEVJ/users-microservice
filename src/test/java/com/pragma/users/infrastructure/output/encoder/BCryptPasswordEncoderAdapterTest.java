package com.pragma.users.infrastructure.output.encoder;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BCryptPasswordEncoderAdapterTest {

    @Test
    void shouldEncodePasswordUsingBcrypt(){

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        BCryptPasswordEncoderAdapter adapter = new BCryptPasswordEncoderAdapter(passwordEncoder);
        String rawPassword = "SecurePassword123";

        String encodedPassword = adapter.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void shouldReturnTrueWhenRawPasswordMatchesEncodedPassword() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        BCryptPasswordEncoderAdapter adapter = new BCryptPasswordEncoderAdapter(passwordEncoder);
        String encodedPassword = passwordEncoder.encode("SecurePassword123");

        assertTrue(adapter.matches("SecurePassword123", encodedPassword));
    }

    @Test
    void shouldReturnFalseWhenRawPasswordDoesNotMatchEncodedPassword() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        BCryptPasswordEncoderAdapter adapter = new BCryptPasswordEncoderAdapter(passwordEncoder);
        String encodedPassword = passwordEncoder.encode("SecurePassword123");

        assertFalse(adapter.matches("WrongPassword", encodedPassword));
    }
}

