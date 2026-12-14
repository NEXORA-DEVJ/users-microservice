package com.pragma.users.domain.spi;

import com.pragma.users.domain.model.User;

import java.util.Optional;

public interface IUserPersistencePort {

    User saveUser(User user);

    boolean existsByEmail(String email);

    boolean existsByDocumentNumber(String documentNumber);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(String email);
}
