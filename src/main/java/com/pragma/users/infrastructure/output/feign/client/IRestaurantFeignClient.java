package com.pragma.users.infrastructure.output.feign.client;

import com.pragma.users.infrastructure.output.feign.dto.RestaurantFeignResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "food-court-microservice", url = "${external.food-court-service.url}")
public interface IRestaurantFeignClient {

    @GetMapping("/api/v1/restaurants/{id}")
    RestaurantFeignResponseDto findRestaurantById(@PathVariable("id") Long id);
}