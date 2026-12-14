package com.pragma.users.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {

    @Schema(description = "User email", example = "admin@plazoleta.com")
    @NotBlank(message = "Email is required")
    private String email;

    @Schema(description = "User raw password", example = "Admin123*")
    @NotBlank(message = "Password is required")
    private String password;
}
