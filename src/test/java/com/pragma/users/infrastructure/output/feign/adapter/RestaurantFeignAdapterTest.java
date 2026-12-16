package com.pragma.users.infrastructure.output.feign.adapter;

import com.pragma.users.domain.exception.ExternalServiceException;
import com.pragma.users.infrastructure.output.feign.client.IRestaurantFeignClient;
import com.pragma.users.infrastructure.output.feign.dto.RestaurantFeignResponseDto;
import feign.FeignException;
import feign.Request;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantFeignAdapterTest {

    private static final Long RESTAURANT_ID = 3L;
    private static final Long OWNER_ID = 8L;

    @Mock
    private IRestaurantFeignClient restaurantFeignClient;

    @InjectMocks
    private RestaurantFeignAdapter restaurantFeignAdapter;

    private Request dummyRequest;

    @BeforeEach
    void setUp() {

        dummyRequest = Request.create(
                Request.HttpMethod.GET,
                "/api/v1/restaurants/3",
                Collections.emptyMap(),
                new byte[0],
                StandardCharsets.UTF_8,
                null
        );
    }

    @Test
    void shouldReturnOwnerIdWhenRestaurantExistsInFoodCourtService() {

        RestaurantFeignResponseDto responseDto = new RestaurantFeignResponseDto();
        responseDto.setId(RESTAURANT_ID);
        responseDto.setOwnerId(OWNER_ID);
        when(restaurantFeignClient.findRestaurantById(RESTAURANT_ID)).thenReturn(responseDto);

        Optional<Long> result = restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID);

        assertTrue(result.isPresent());
        assertEquals(OWNER_ID, result.get());
        verify(restaurantFeignClient, times(1)).findRestaurantById(RESTAURANT_ID);
    }

    @Test
    void shouldReturnEmptyOptionalWhenResponseBodyIsNull() {

        when(restaurantFeignClient.findRestaurantById(RESTAURANT_ID)).thenReturn(null);

        Optional<Long> result = restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyOptionalWhenOwnerIdIsNull() {

        RestaurantFeignResponseDto responseDto = new RestaurantFeignResponseDto();
        responseDto.setId(RESTAURANT_ID);
        when(restaurantFeignClient.findRestaurantById(RESTAURANT_ID)).thenReturn(responseDto);

        Optional<Long> result = restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyOptionalWhenFoodCourtServiceReturnsNotFound() {

        FeignException.NotFound notFoundException = new FeignException.NotFound(
                "Restaurant not found",
                dummyRequest,
                new byte[0],
                Collections.emptyMap()
        );
        when(restaurantFeignClient.findRestaurantById(RESTAURANT_ID)).thenThrow(notFoundException);

        Optional<Long> result = restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExternalServiceExceptionWhenFoodCourtServiceIsUnavailable() {

        FeignException.ServiceUnavailable unavailableException = new FeignException.ServiceUnavailable(
                "Service unavailable",
                dummyRequest,
                new byte[0],
                Collections.emptyMap()
        );
        when(restaurantFeignClient.findRestaurantById(RESTAURANT_ID)).thenThrow(unavailableException);

        assertThrows(ExternalServiceException.class,
                () -> restaurantFeignAdapter.findOwnerIdByRestaurantId(RESTAURANT_ID));
    }
}