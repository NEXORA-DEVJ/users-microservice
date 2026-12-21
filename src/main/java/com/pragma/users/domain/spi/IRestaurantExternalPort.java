package com.pragma.users.domain.spi;

import java.util.Optional;

public interface IRestaurantExternalPort {

    Optional<Long> findOwnerIdByRestaurantId(Long restaurantId);

    void assignEmployee(Long restaurantId, Long employeeId);
}