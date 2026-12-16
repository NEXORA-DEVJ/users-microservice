package com.pragma.users.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UserResponseDto {

    @Schema(description = "Generated user identifier", example = "1")
    private Long id;

    @Schema(description = "User first name", example = "Jann")
    private String firstName;

    @Schema(description = "User last name", example = "Ortiz")
    private String lastName;

    @Schema(description = "User identity document number", example = "1094045411")
    private String documentNumber;

    @Schema(description = "User phone number", example = "+573118864781")
    private String phone;

    @Schema(description = "User birth date", example = "2004-09-14")
    private LocalDate birthDate;

    @Schema(description = "User email address", example = "jannpierre00@gmail.com")
    private String email;

    @Schema(description = "Assigned role name", example = "OWNER")
    private String role;

    @Schema(description = "Restaurant the user works for (only employees have one)", example = "3")
    private Long restaurantId;
}