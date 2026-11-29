package com.pragma.users.domain.spi;

import com.pragma.users.domain.model.User;

public interface IUserPersistencePort {

    User saveUser(User user);

    Boolean existsByEmail(String email);

    Boolean existsByDocumentNumber(String documentNumber);
}
