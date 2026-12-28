package com.pragma.users.application.handler;

import com.pragma.users.application.dto.request.CreateClientRequestDto;
import com.pragma.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.users.application.dto.response.UserResponseDto;

public interface IUserHandler {

    UserResponseDto createOwner(CreateOwnerRequestDto createOwnerRequestDto);

    UserResponseDto createEmployee(CreateEmployeeRequestDto createEmployeeRequestDto);

    UserResponseDto createClient(CreateClientRequestDto createClientRequestDto);

    UserResponseDto findUserById(Long id);
}