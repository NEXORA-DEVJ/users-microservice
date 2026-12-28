package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.CreateClientRequestDto;
import com.pragma.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.users.application.dto.response.UserResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.USERS)
@RequiredArgsConstructor
@Tag(name = "Users", description = "Endpoints for user management")
public class UserRestController {

    private final IUserHandler userHandler;

    @Operation(summary = "Create a new restaurant owner")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Owner created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or underage owner"),
            @ApiResponse(responseCode = "409", description = "User with email or document already exists")
    })
    @PostMapping(ApiPaths.OWNER_SEGMENT)
    public ResponseEntity<UserResponseDto> createOwner(
            @Valid @RequestBody CreateOwnerRequestDto createOwnerRequestDto
    ) {
        UserResponseDto createdOwner = userHandler.createOwner(createOwnerRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOwner);
    }

    @Operation(summary = "Create a new employee for a restaurant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not the owner of the restaurant"),
            @ApiResponse(responseCode = "404", description = "Restaurant not found"),
            @ApiResponse(responseCode = "409", description = "User with email or document already exists"),
            @ApiResponse(responseCode = "503", description = "Food court service unavailable")
    })
    @PostMapping(ApiPaths.EMPLOYEE_SEGMENT)
    public ResponseEntity<UserResponseDto> createEmployee(
            @Valid @RequestBody CreateEmployeeRequestDto createEmployeeRequestDto
    ) {
        UserResponseDto createdEmployee = userHandler.createEmployee(createEmployeeRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }

    @Operation(summary = "Register a new client account (no authentication required)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Client created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "409", description = "User with email or document already exists")
    })
    @PostMapping(ApiPaths.CLIENT_SEGMENT)
    public ResponseEntity<UserResponseDto> createClient(
            @Valid @RequestBody CreateClientRequestDto createClientRequestDto
    ) {
        UserResponseDto createdClient = userHandler.createClient(createClientRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdClient);
    }

    @Operation(summary = "Find a user by id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "400", description = "Invalid user id"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping(ApiPaths.ID_SEGMENT)
    public ResponseEntity<UserResponseDto> findUserById(@PathVariable Long id) {

        return ResponseEntity.ok(userHandler.findUserById(id));
    }
}