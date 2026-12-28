package com.pragma.users.application.dto.request;

import com.pragma.users.application.util.RequestValidationMessages;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateClientRequestDto {

    @Schema(description = "Client first name", example = "Laura")
    @NotBlank(message = RequestValidationMessages.FIRST_NAME_REQUIRED)
    private String firstName;

    @Schema(description = "Client last name", example = "Martinez")
    @NotBlank(message = RequestValidationMessages.LAST_NAME_REQUIRED)
    private String lastName;

    @Schema(description = "Client numeric identity document", example = "1094555666")
    @NotBlank(message = RequestValidationMessages.DOCUMENT_NUMBER_REQUIRED)
    private String documentNumber;

    @Schema(description = "Client phone number (max 13 chars, optional '+')", example = "+573005556677")
    @NotBlank(message = RequestValidationMessages.PHONE_REQUIRED)
    private String phone;

    @Schema(description = "Client email address", example = "laura@example.com")
    @NotBlank(message = RequestValidationMessages.EMAIL_REQUIRED)
    private String email;

    @Schema(description = "Client raw password", example = "SecurePass123!")
    @NotBlank(message = RequestValidationMessages.PASSWORD_REQUIRED)
    private String password;
}