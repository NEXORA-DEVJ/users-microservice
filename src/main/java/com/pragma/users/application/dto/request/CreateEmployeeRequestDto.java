package com.pragma.users.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateEmployeeRequestDto {

    @Schema(description = "Employee first name", example = "Pedro")
    @NotBlank(message = "First name is required")
    private String firstName;

    @Schema(description = "Employee last name", example = "Gomez")
    @NotBlank(message = "Last name is required")
    private String lastName;

    @Schema(description = "Employee numeric identity document", example = "1094000111")
    @NotBlank(message = "Document number is required")
    private String documentNumber;

    @Schema(description = "Employee phone number (max 13 chars, optional '+')", example = "+573001112233")
    @NotBlank(message = "Phone is required")
    private String phone;

    @Schema(description = "Employee email address", example = "pedro@example.com")
    @NotBlank(message = "Email is required")
    private String email;

    @Schema(description = "Employee raw password", example = "SecurePass123!")
    @NotBlank(message = "Password is required")
    private String password;

    @Schema(description = "Restaurant the employee will work for", example = "3")
    @NotNull(message = "Restaurant id is required")
    private Long restaurantId;
}