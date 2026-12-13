package com.pragma.users.domain.usecase;

import com.pragma.users.domain.exception.InvalidCredentialsException;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IPasswordEncoderPort;
import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.util.DomainConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseTest {

    private static final String EMAIL = "owner@gmail.com";
    private static final String RAW_PASSWORD = "Secret123*";
    private static final String ENCODED_PASSWORD = "$2a$10$encodedPassword";
    private static final String TOKEN = "generated.jwt.token";

    @Mock
    private IUserPersistencePort userPersistencePort;

    @Mock
    private IPasswordEncoderPort passwordEncoderPort;

    @Mock
    private ITokenProviderPort tokenProviderPort;

    @InjectMocks
    private AuthUseCase authUseCase;

    @Test
    void shouldReturnTokenWhenCredentialsAreValid() {

        User user = buildUser();
        when(userPersistencePort.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(passwordEncoderPort.matches(RAW_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
        when(tokenProviderPort.generateToken(user)).thenReturn(TOKEN);

        String token = authUseCase.login(EMAIL, RAW_PASSWORD);

        assertEquals(TOKEN, token);
    }

    @Test
    void shouldThrowInvalidCredentialsExceptionWhenEmailDoesNotExist() {

        when(userPersistencePort.findByEmail(EMAIL)).thenReturn(Optional.empty());

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authUseCase.login(EMAIL, RAW_PASSWORD));

        assertEquals(DomainConstants.INVALID_CREDENTIALS_MESSAGE, exception.getMessage());
        verify(passwordEncoderPort, never()).matches(anyString(), anyString());
        verify(tokenProviderPort, never()).generateToken(any());
    }

    @Test
    void shouldThrowInvalidCredentialsExceptionWhenPasswordDoesNotMatch() {

        when(userPersistencePort.findByEmail(EMAIL)).thenReturn(Optional.of(buildUser()));
        when(passwordEncoderPort.matches(RAW_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authUseCase.login(EMAIL, RAW_PASSWORD));

        assertEquals(DomainConstants.INVALID_CREDENTIALS_MESSAGE, exception.getMessage());
        verify(tokenProviderPort, never()).generateToken(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowInvalidCredentialsExceptionWhenEmailIsBlank(String blankEmail) {

        assertThrows(InvalidCredentialsException.class, () -> authUseCase.login(blankEmail, RAW_PASSWORD));

        verifyNoInteractions(userPersistencePort, passwordEncoderPort, tokenProviderPort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldThrowInvalidCredentialsExceptionWhenPasswordIsBlank(String blankPassword) {

        assertThrows(InvalidCredentialsException.class, () -> authUseCase.login(EMAIL, blankPassword));

        verifyNoInteractions(userPersistencePort, passwordEncoderPort, tokenProviderPort);
    }

    private User buildUser() {

        User user = new User();
        user.setId(1L);
        user.setEmail(EMAIL);
        user.setPassword(ENCODED_PASSWORD);
        return user;
    }
}