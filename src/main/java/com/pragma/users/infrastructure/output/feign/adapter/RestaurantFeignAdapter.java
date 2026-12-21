package com.pragma.users.infrastructure.output.feign.adapter;

import com.pragma.users.domain.exception.ExternalServiceException;
import com.pragma.users.domain.spi.IRestaurantExternalPort;
import com.pragma.users.infrastructure.output.feign.client.IRestaurantFeignClient;
import com.pragma.users.infrastructure.output.feign.dto.AssignEmployeeFeignRequestDto;
import com.pragma.users.infrastructure.output.feign.dto.RestaurantFeignResponseDto;
import feign.FeignException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RestaurantFeignAdapter implements IRestaurantExternalPort {

    private static final String RESTAURANT_NOT_FOUND_LOG_MESSAGE =
            "Restaurant with id {} was not found in food court microservice";
    private static final String COMMUNICATION_ERROR_LOG_MESSAGE =
            "Error communicating with food court microservice for restaurant id {}";
    private static final String ASSIGN_EMPLOYEE_ERROR_LOG_MESSAGE =
            "Error assigning employee {} to restaurant {} in food court microservice";
    private static final String FOOD_COURT_SERVICE_UNAVAILABLE_MESSAGE = "Error communicating with food court service";

    private final IRestaurantFeignClient restaurantFeignClient;

    @Override
    public Optional<Long> findOwnerIdByRestaurantId(Long restaurantId) {

        try {

            RestaurantFeignResponseDto restaurantResponse = restaurantFeignClient.findRestaurantById(restaurantId);

            return Optional.ofNullable(restaurantResponse).map(RestaurantFeignResponseDto::getOwnerId);

        } catch (FeignException.NotFound exception) {

            log.warn(RESTAURANT_NOT_FOUND_LOG_MESSAGE, restaurantId, exception);

            return Optional.empty();

        } catch (FeignException exception) {

            log.error(COMMUNICATION_ERROR_LOG_MESSAGE, restaurantId, exception);
            throw new ExternalServiceException(FOOD_COURT_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }

    @Override
    public void assignEmployee(Long restaurantId, Long employeeId) {

        try {

            restaurantFeignClient.assignEmployee(restaurantId, new AssignEmployeeFeignRequestDto(employeeId));

        } catch (FeignException exception) {

            log.error(ASSIGN_EMPLOYEE_ERROR_LOG_MESSAGE, employeeId, restaurantId, exception);
            throw new ExternalServiceException(FOOD_COURT_SERVICE_UNAVAILABLE_MESSAGE);
        }
    }
}