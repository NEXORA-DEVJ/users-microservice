package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.LoginRequestDto;
import com.pragma.users.application.dto.response.LoginResponseDto;
import com.pragma.users.application.handler.IAuthHandler;
import com.pragma.users.domain.exception.InvalidCredentialsException;
import com.pragma.users.domain.util.DomainConstants;
import com.pragma.users.infrastructure.exceptionhandler.ControllerAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthRestControllerTest {

    private static final String LOGIN_URL = "/api/v1/auth/login";
    private static final String EMAIL = "admin@plazoleta.com";
    private static final String PASSWORD = "Admin123*";
    private static final String WRONG_PASSWORD = "WrongPass";
    private static final String BLANK_EMAIL = "";
    private static final String TOKEN = "generated.jwt.token";

    @Mock
    private IAuthHandler authHandler;

    @InjectMocks
    private AuthRestController authRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(authRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void shouldReturnOkWithTokenWhenCredentialsAreValid() throws Exception {

        when(authHandler.login(any(LoginRequestDto.class))).thenReturn(new LoginResponseDto(TOKEN));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest(EMAIL, PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(TOKEN));
    }

    @Test
    void shouldReturnUnauthorizedWhenCredentialsAreInvalid() throws Exception {

        when(authHandler.login(any(LoginRequestDto.class)))
                .thenThrow(new InvalidCredentialsException(DomainConstants.INVALID_CREDENTIALS_MESSAGE));

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest(EMAIL, WRONG_PASSWORD))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(DomainConstants.INVALID_CREDENTIALS_MESSAGE));
    }

    @Test
    void shouldReturnBadRequestWhenEmailIsBlank() throws Exception {

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildRequest(BLANK_EMAIL, PASSWORD))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authHandler);
    }

    private LoginRequestDto buildRequest(String email, String password) {

        LoginRequestDto request = new LoginRequestDto();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }
}