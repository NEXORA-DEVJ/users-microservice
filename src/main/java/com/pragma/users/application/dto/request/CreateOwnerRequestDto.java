package com.pragma.users.application.dto.request;

import com.pragma.users.application.util.RequestValidationMessages;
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
    @NotBlank(message = RequestValidationMessages.FIRST_NAME_REQUIRED)
    private String firstName;

    @Schema(description = "Owner last name", example = "Ortiz")
    @NotBlank(message = RequestValidationMessages.LAST_NAME_REQUIRED)
    private String lastName;

    @Schema(description = "Owner numeric identity document", example = "1094045411")
    @NotBlank(message = RequestValidationMessages.DOCUMENT_NUMBER_REQUIRED)
    private String documentNumber;

    @Schema(description = "Owner phone number (max 13 chars, optional '+')", example = "+573118864781")
    @NotBlank(message = RequestValidationMessages.PHONE_REQUIRED)
    private String phone;

    @Schema(description = "Owner birth date (YYYY-MM-DD, must be 18+)", example = "2004-09-14")
    @NotNull(message = RequestValidationMessages.BIRTH_DATE_REQUIRED)
    private LocalDate birthDate;

    @Schema(description = "Owner email address", example = "jannpierre00@gmail.com")
    @NotBlank(message = RequestValidationMessages.EMAIL_REQUIRED)
    private String email;

    @Schema(description = "Owner raw password", example = "SecurePass123!")
    @NotBlank(message = RequestValidationMessages.PASSWORD_REQUIRED)
    private String password;
}