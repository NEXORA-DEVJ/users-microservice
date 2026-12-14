package com.pragma.users.application.handler.impl;

import com.pragma.users.application.dto.request.LoginRequestDto;
import com.pragma.users.application.dto.response.LoginResponseDto;
import com.pragma.users.domain.api.IAuthServicePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthHandlerTest {

    private static final String EMAIL = "admin@plazoleta.com";
    private static final String PASSWORD = "Admin123*";
    private static final String TOKEN = "generated.jwt.token";

    @Mock
    private IAuthServicePort authServicePort;

    @InjectMocks
    private AuthHandler authHandler;

    @Test
    void shouldReturnTokenFromServicePort() {

        LoginRequestDto request = new LoginRequestDto();
        request.setEmail(EMAIL);
        request.setPassword(PASSWORD);
        when(authServicePort.login(EMAIL, PASSWORD)).thenReturn(TOKEN);

        LoginResponseDto response = authHandler.login(request);

        assertEquals(TOKEN, response.getToken());
        verify(authServicePort).login(EMAIL, PASSWORD);
    }
}