package com.pragma.users.infrastructure.output.feign.adapter;

import com.pragma.users.domain.exception.ExternalServiceException;
import com.pragma.users.domain.spi.IRestaurantExternalPort;
import com.pragma.users.infrastructure.output.feign.client.IRestaurantFeignClient;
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

    private final IRestaurantFeignClient restaurantFeignClient;

    @Override
    public Optional<Long> findOwnerIdByRestaurantId(Long restaurantId) {

        try {

            RestaurantFeignResponseDto restaurantResponse = restaurantFeignClient.findRestaurantById(restaurantId);

            return Optional.ofNullable(restaurantResponse).map(RestaurantFeignResponseDto::getOwnerId);

        } catch (FeignException.NotFound exception) {

            log.warn("Restaurant with id {} was not found in food court microservice", restaurantId, exception);

            return Optional.empty();

        } catch (FeignException exception) {

            log.error("Error communicating with food court microservice for restaurant id {}", restaurantId, exception);
            throw new ExternalServiceException("Error communicating with food court service");
        }
    }
}