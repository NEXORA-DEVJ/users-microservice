package com.pragma.users.domain.spi;

import com.pragma.users.domain.model.User;

public interface ITokenProviderPort {

    String generateToken(User user);
}