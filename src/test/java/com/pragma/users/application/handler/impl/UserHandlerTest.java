package com.pragma.users.application.handler.impl;

import com.pragma.users.application.dto.request.CreateClientRequestDto;
import com.pragma.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.users.application.dto.response.UserResponseDto;
import com.pragma.users.application.mapper.IUserRequestMapper;
import com.pragma.users.application.mapper.IUserResponseMapper;
import com.pragma.users.domain.api.IUserServicePort;
import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.RoleName;
import com.pragma.users.domain.model.User;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserHandlerTest {

    @Mock
    private IUserServicePort userServicePort;

    @Mock
    private IUserRequestMapper userRequestMapper;

    @Mock
    private IUserResponseMapper userResponseMapper;

    @InjectMocks
    private UserHandler userHandler;

    private CreateOwnerRequestDto requestDto;
    private User mappedUser;
    private User createdUser;
    private UserResponseDto expectedResponseDto;

    @BeforeEach
    void setUp(){

        requestDto = new CreateOwnerRequestDto();
        requestDto.setFirstName("Jann");
        requestDto.setLastName("Ortiz");
        requestDto.setDocumentNumber("1094045411");
        requestDto.setPhone("+573118864781");
        requestDto.setBirthDate(LocalDate.of(2004, 9, 14));
        requestDto.setEmail("jannpierre00@gmail.com");
        requestDto.setPassword("SecurePass123!");

        mappedUser = new User();
        mappedUser.setFirstName(requestDto.getFirstName());
        mappedUser.setLastName(requestDto.getLastName());
        mappedUser.setDocumentNumber(requestDto.getDocumentNumber());
        mappedUser.setPhone(requestDto.getPhone());
        mappedUser.setBirthDate(requestDto.getBirthDate());
        mappedUser.setEmail(requestDto.getEmail());
        mappedUser.setPassword(requestDto.getPassword());

        Role ownerRole = new Role(2L, RoleName.OWNER.name(), "Restaurant owner");

        createdUser = new User();
        createdUser.setId(1L);
        createdUser.setFirstName(requestDto.getFirstName());
        createdUser.setLastName(requestDto.getLastName());
        createdUser.setDocumentNumber(requestDto.getDocumentNumber());
        createdUser.setPhone(requestDto.getPhone());
        createdUser.setBirthDate(requestDto.getBirthDate());
        createdUser.setEmail(requestDto.getEmail());
        createdUser.setPassword("$2a$10$encodedHash");
        createdUser.setRole(ownerRole);

        expectedResponseDto = new UserResponseDto();
        expectedResponseDto.setId(1L);
        expectedResponseDto.setFirstName("Jann");
        expectedResponseDto.setLastName("Ortiz");
        expectedResponseDto.setDocumentNumber("1094045411");
        expectedResponseDto.setPhone("+573118864781");
        expectedResponseDto.setBirthDate(LocalDate.of(2004, 9, 14));
        expectedResponseDto.setEmail("jannpierre00@gmail.com");
        expectedResponseDto.setRole(RoleName.OWNER.name());
    }

    @Test
    void shouldOrchestrateOwnerCreationSuccessfully() {

        when(userRequestMapper.toUser(requestDto)).thenReturn(mappedUser);
        when(userServicePort.createOwner(mappedUser)).thenReturn(createdUser);
        when(userResponseMapper.toResponseDto(createdUser)).thenReturn(expectedResponseDto);

        UserResponseDto actualResponse = userHandler.createOwner(requestDto);

        assertNotNull(actualResponse);
        assertEquals(expectedResponseDto.getId(), actualResponse.getId());
        assertEquals(RoleName.OWNER.name(), actualResponse.getRole());
        verify(userRequestMapper, times(1)).toUser(requestDto);
        verify(userServicePort, times(1)).createOwner(mappedUser);
        verify(userResponseMapper, times(1)).toResponseDto(createdUser);
    }

    @Test
    void shouldFindUserByIdSuccessfully() {

        when(userServicePort.findUserById(1L)).thenReturn(createdUser);
        when(userResponseMapper.toResponseDto(createdUser)).thenReturn(expectedResponseDto);

        UserResponseDto actualResponse = userHandler.findUserById(1L);

        assertNotNull(actualResponse);
        assertEquals(1L, actualResponse.getId());
        assertEquals(RoleName.OWNER.name(), actualResponse.getRole());
        verify(userServicePort, times(1)).findUserById(1L);
        verify(userResponseMapper, times(1)).toResponseDto(createdUser);
    }

    @Test
    void shouldOrchestrateEmployeeCreationSuccessfully() {

        CreateEmployeeRequestDto employeeRequestDto = new CreateEmployeeRequestDto();
        employeeRequestDto.setRestaurantId(3L);
        when(userRequestMapper.toUser(employeeRequestDto)).thenReturn(mappedUser);
        when(userServicePort.createEmployee(mappedUser, 3L)).thenReturn(createdUser);
        when(userResponseMapper.toResponseDto(createdUser)).thenReturn(expectedResponseDto);

        UserResponseDto actualResponse = userHandler.createEmployee(employeeRequestDto);

        assertEquals(expectedResponseDto, actualResponse);
        verify(userServicePort, times(1)).createEmployee(mappedUser, 3L);
    }

    @Test
    void shouldOrchestrateClientCreationSuccessfully() {

        CreateClientRequestDto clientRequestDto = new CreateClientRequestDto();
        when(userRequestMapper.toUser(clientRequestDto)).thenReturn(mappedUser);
        when(userServicePort.createClient(mappedUser)).thenReturn(createdUser);
        when(userResponseMapper.toResponseDto(createdUser)).thenReturn(expectedResponseDto);

        UserResponseDto actualResponse = userHandler.createClient(clientRequestDto);

        assertEquals(expectedResponseDto, actualResponse);
        verify(userRequestMapper, times(1)).toUser(clientRequestDto);
        verify(userServicePort, times(1)).createClient(mappedUser);
    }
}