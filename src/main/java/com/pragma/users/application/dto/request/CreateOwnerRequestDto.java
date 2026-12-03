package com.pragma.users.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CreateOwnerRequestDto {

    @Schema(description = "Owner first name", example = "Jann")
    @NotBlank(message = "First name is required")
    private String firstName;

    @Schema(description = "Owner last name", example = "Ortiz")
    @NotBlank(message = "Last name is required")
    private String lastName;

    @Schema(description = "Owner numeric identity document", example = "1094045411")
    @NotBlank(message = "Document number is required")
    private String documentNumber;

    @Schema(description = "Owner phone number (max 13 chars, optional '+')", example = "+573118864781")
    @NotBlank(message = "Phone is required")
    private String phone;

    @Schema(description = "Owner birth date (YYYY-MM-DD, must be 18+)", example = "2004-09-14")
    @NotNull(message = "Birth date is required")
    private LocalDate birthDate;

    @Schema(description = "Owner email address", example = "jannpierre00@gmail.com")
    @NotBlank(message = "Email is required")
    private String email;

    @Schema(description = "Owner raw password", example = "SecurePass123!")
    @NotBlank(message = "Password is required")
    private String password;
}
