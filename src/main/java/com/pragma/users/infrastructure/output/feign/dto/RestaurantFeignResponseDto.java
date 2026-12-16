package com.pragma.users.infrastructure.output.feign.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class RestaurantFeignResponseDto {

    private Long id;
    private Long ownerId;
}