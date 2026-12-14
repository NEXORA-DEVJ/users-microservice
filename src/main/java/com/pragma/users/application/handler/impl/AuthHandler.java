package com.pragma.users.application.handler.impl;

import com.pragma.users.application.dto.request.LoginRequestDto;
import com.pragma.users.application.dto.response.LoginResponseDto;
import com.pragma.users.application.handler.IAuthHandler;
import com.pragma.users.domain.api.IAuthServicePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthHandler implements IAuthHandler {

    private final IAuthServicePort authServicePort;

    @Override
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {

        String token = authServicePort.login(loginRequestDto.getEmail(), loginRequestDto.getPassword());
        return new LoginResponseDto(token);
    }
}