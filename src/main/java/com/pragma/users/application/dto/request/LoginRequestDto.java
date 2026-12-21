package com.pragma.users.application.dto.request;

import com.pragma.users.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDto {

    @Schema(description = "User email", example = "admin@plazoleta.com")
    @NotBlank(message = RequestValidationMessages.EMAIL_REQUIRED)
    private String email;

    @Schema(description = "User raw password", example = "Admin123*")
    @NotBlank(message = RequestValidationMessages.PASSWORD_REQUIRED)
    private String password;
}