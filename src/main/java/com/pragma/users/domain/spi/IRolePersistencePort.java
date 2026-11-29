package com.pragma.users.domain.spi;

import com.pragma.users.domain.model.Role;

import java.util.Optional;

public interface IRolePersistencePort {

    Optional<Role> findByName(String name);
}
