package com.pragma.users.infrastructure.output.encoder;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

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
}

