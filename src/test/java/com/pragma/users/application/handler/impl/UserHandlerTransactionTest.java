package com.pragma.users.application.handler.impl;

import com.pragma.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.exception.ExternalServiceException;
import com.pragma.users.domain.spi.IAuthenticatedUserPort;
import com.pragma.users.domain.spi.IRestaurantExternalPort;
import com.pragma.users.domain.spi.IUserPersistencePort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@SpringBootTest
class UserHandlerTransactionTest {

    private static final Long RESTAURANT_ID = 3L;
    private static final Long OWNER_ID = 8L;
    private static final String EMPLOYEE_EMAIL = "rollback.employee@example.com";

    @Autowired
    private IUserHandler userHandler;

    @Autowired
    private IUserPersistencePort userPersistencePort;

    @MockitoBean
    private IRestaurantExternalPort restaurantExternalPort;

    @MockitoBean
    private IAuthenticatedUserPort authenticatedUserPort;

    @Test
    void shouldRollBackEmployeeInsertWhenFoodCourtCannotAssignIt() {

        when(restaurantExternalPort.findOwnerIdByRestaurantId(RESTAURANT_ID)).thenReturn(Optional.of(OWNER_ID));
        when(authenticatedUserPort.getAuthenticatedUserId()).thenReturn(OWNER_ID);
        doThrow(new ExternalServiceException("Error communicating with food court service"))
                .when(restaurantExternalPort).assignEmployee(eq(RESTAURANT_ID), any(Long.class));

        assertThrows(ExternalServiceException.class, () -> userHandler.createEmployee(buildEmployeeRequest()));

        assertFalse(userPersistencePort.existsByEmail(EMPLOYEE_EMAIL));
    }

    private CreateEmployeeRequestDto buildEmployeeRequest() {

        CreateEmployeeRequestDto employeeRequest = new CreateEmployeeRequestDto();
        employeeRequest.setFirstName("Pedro");
        employeeRequest.setLastName("Gomez");
        employeeRequest.setDocumentNumber("1094000999");
        employeeRequest.setPhone("+573001112233");
        employeeRequest.setEmail(EMPLOYEE_EMAIL);
        employeeRequest.setPassword("SecurePass123!");
        employeeRequest.setRestaurantId(RESTAURANT_ID);
        return employeeRequest;
    }
}