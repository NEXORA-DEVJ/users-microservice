package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.LoginRequestDto;
import com.pragma.users.application.dto.response.LoginResponseDto;
import com.pragma.users.application.handler.IAuthHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUTH)
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user authentication")
public class AuthRestController {

    private final IAuthHandler authHandler;

    @Operation(summary = "Log in with email and password")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful, token returned"),
            @ApiResponse(responseCode = "400", description = "Email or password missing"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    @PostMapping(ApiPaths.LOGIN_SEGMENT)
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto loginRequestDto) {

        return ResponseEntity.ok(authHandler.login(loginRequestDto));
    }
}