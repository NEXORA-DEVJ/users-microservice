package com.pragma.users.application.dto.request;

import com.pragma.users.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateEmployeeRequestDto {

    @Schema(description = "Employee first name", example = "Pedro")
    @NotBlank(message = RequestValidationMessages.FIRST_NAME_REQUIRED)
    private String firstName;

    @Schema(description = "Employee last name", example = "Gomez")
    @NotBlank(message = RequestValidationMessages.LAST_NAME_REQUIRED)
    private String lastName;

    @Schema(description = "Employee numeric identity document", example = "1094000111")
    @NotBlank(message = RequestValidationMessages.DOCUMENT_NUMBER_REQUIRED)
    private String documentNumber;

    @Schema(description = "Employee phone number (max 13 chars, optional '+')", example = "+573001112233")
    @NotBlank(message = RequestValidationMessages.PHONE_REQUIRED)
    private String phone;

    @Schema(description = "Employee email address", example = "pedro@example.com")
    @NotBlank(message = RequestValidationMessages.EMAIL_REQUIRED)
    private String email;

    @Schema(description = "Employee raw password", example = "SecurePass123!")
    @NotBlank(message = RequestValidationMessages.PASSWORD_REQUIRED)
    private String password;

    @Schema(description = "Restaurant the employee will work for", example = "3")
    @NotNull(message = RequestValidationMessages.RESTAURANT_ID_REQUIRED)
    private Long restaurantId;
}