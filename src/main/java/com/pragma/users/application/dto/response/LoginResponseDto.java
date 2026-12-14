package com.pragma.users.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponseDto {

    @Schema(description = "JWT to send in the Authorization header as 'Bearer <token>'")
    private String token;
}