package com.pragma.users.domain.usecase;

import com.pragma.users.domain.api.IAuthServicePort;
import com.pragma.users.domain.exception.InvalidCredentialsException;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.IPasswordEncoderPort;
import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.domain.spi.IUserPersistencePort;
import com.pragma.users.domain.util.DomainConstants;

public class AuthUseCase implements IAuthServicePort {

    private final IUserPersistencePort userPersistencePort;
    private final IPasswordEncoderPort passwordEncoderPort;
    private final ITokenProviderPort tokenProviderPort;

    public AuthUseCase(IUserPersistencePort userPersistencePort,
                       IPasswordEncoderPort passwordEncoderPort,
                       ITokenProviderPort tokenProviderPort) {
        this.userPersistencePort = userPersistencePort;
        this.passwordEncoderPort = passwordEncoderPort;
        this.tokenProviderPort = tokenProviderPort;
    }

    @Override
    public String login(String email, String password) {

        if (isBlank(email) || isBlank(password)) {
            throw new InvalidCredentialsException(DomainConstants.INVALID_CREDENTIALS_MESSAGE);
        }

        User user = userPersistencePort.findByEmail(email)
                .filter(foundUser -> passwordEncoderPort.matches(password, foundUser.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException(DomainConstants.INVALID_CREDENTIALS_MESSAGE));

        return tokenProviderPort.generateToken(user);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}