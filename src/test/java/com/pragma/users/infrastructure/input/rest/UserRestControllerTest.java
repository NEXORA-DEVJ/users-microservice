package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.CreateClientRequestDto;
import com.pragma.users.application.dto.request.CreateEmployeeRequestDto;
import com.pragma.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.users.application.dto.response.UserResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.exception.ExternalServiceException;
import com.pragma.users.domain.exception.NotRestaurantOwnerException;
import com.pragma.users.domain.exception.RestaurantNotFoundException;
import com.pragma.users.domain.exception.UnderageUserException;
import com.pragma.users.domain.exception.UserAlreadyExistsException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.domain.model.RoleName;
import com.pragma.users.infrastructure.exceptionhandler.ControllerAdvisor;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserRestControllerTest {

    private static final String CREATE_OWNER_URL = "/api/v1/users/owner";
    private static final String GET_USER_BY_ID_URL = "/api/v1/users/{id}";
    private static final String CREATE_EMPLOYEE_URL = "/api/v1/users/employee";
    private static final String CREATE_CLIENT_URL = "/api/v1/users/client";

    @Mock
    private IUserHandler userHandler;

    @InjectMocks
    private UserRestController userRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private CreateOwnerRequestDto requestDto;
    private UserResponseDto responseDto;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(userRestController)
                .setControllerAdvice(new ControllerAdvisor())
                .build();
        objectMapper = new ObjectMapper();

        requestDto = new CreateOwnerRequestDto();
        requestDto.setFirstName("Jann");
        requestDto.setLastName("Ortiz");
        requestDto.setDocumentNumber("1094045411");
        requestDto.setPhone("+573118864781");
        requestDto.setBirthDate(LocalDate.of(2000, 9, 14));
        requestDto.setEmail("jannpierre00@gmail.com");
        requestDto.setPassword("SecurePass123!");

        responseDto = new UserResponseDto();
        responseDto.setId(1L);
        responseDto.setFirstName("Jann");
        responseDto.setLastName("Ortiz");
        responseDto.setDocumentNumber("1094045411");
        responseDto.setPhone("+573118864781");
        responseDto.setBirthDate(LocalDate.of(2000, 9, 14));
        responseDto.setEmail("jannpierre00@gmail.com");
        responseDto.setRole(RoleName.OWNER.name());
    }

    @Test
    void shouldReturnCreatedWhenOwnerRequestIsValid() throws Exception {

        when(userHandler.createOwner(any(CreateOwnerRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("jannpierre00@gmail.com"))
                .andExpect(jsonPath("$.role").value(RoleName.OWNER.name()));

        verify(userHandler, times(1)).createOwner(any(CreateOwnerRequestDto.class));
    }

    @Test
    void shouldReturnBadRequestWhenMandatoryFieldIsBlank() throws Exception {

        requestDto.setFirstName("");

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400));

        verifyNoInteractions(userHandler);
    }

    @Test
    void shouldReturnConflictWhenOwnerAlreadyExists() throws Exception {

        when(userHandler.createOwner(any(CreateOwnerRequestDto.class)))
                .thenThrow(new UserAlreadyExistsException("A user with this email already exists"));

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.message").value("A user with this email already exists"));
    }

    @Test
    void shouldReturnBadRequestWhenOwnerIsUnderage() throws Exception {

        when(userHandler.createOwner(any(CreateOwnerRequestDto.class)))
                .thenThrow(new UnderageUserException("Owner must be at least 18 years old"));

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("Owner must be at least 18 years old"));
    }

    @Test
    void shouldReturnOkWhenUserIdExists() throws Exception {

        when(userHandler.findUserById(1L)).thenReturn(responseDto);

        mockMvc.perform(get(GET_USER_BY_ID_URL, 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.role").value(RoleName.OWNER.name()));

        verify(userHandler, times(1)).findUserById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {

        when(userHandler.findUserById(99L))
                .thenThrow(new UserNotFoundException("User with id 99 was not found"));

        mockMvc.perform(get(GET_USER_BY_ID_URL, 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("User with id 99 was not found"));
    }

    @Test
    void shouldReturnCreatedWhenEmployeeRequestIsValid() throws Exception {

        responseDto.setRole(RoleName.EMPLOYEE.name());
        when(userHandler.createEmployee(any(CreateEmployeeRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildEmployeeRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value(RoleName.EMPLOYEE.name()))
                .andExpect(jsonPath("$.restaurantId").doesNotExist());
    }

    @Test
    void shouldReturnBadRequestWhenEmployeeRestaurantIdIsMissing() throws Exception {

        CreateEmployeeRequestDto employeeRequest = buildEmployeeRequest();
        employeeRequest.setRestaurantId(null);

        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("restaurantId: Restaurant id is required"));

        verifyNoInteractions(userHandler);
    }

    @Test
    void shouldReturnForbiddenWhenOwnerDoesNotOwnTheRestaurant() throws Exception {

        assertEmployeeCreationFails(new NotRestaurantOwnerException("not the owner"), 403);
    }

    @Test
    void shouldReturnNotFoundWhenEmployeeRestaurantDoesNotExist() throws Exception {

        assertEmployeeCreationFails(new RestaurantNotFoundException("restaurant not found"), 404);
    }

    @Test
    void shouldReturnServiceUnavailableWhenFoodCourtServiceFails() throws Exception {

        assertEmployeeCreationFails(new ExternalServiceException("food court down"), 503);
    }

    @Test
    void shouldReturnCreatedWhenClientRequestIsValid() throws Exception {

        responseDto.setRole(RoleName.CLIENT.name());
        responseDto.setBirthDate(null);
        when(userHandler.createClient(any(CreateClientRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post(CREATE_CLIENT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildClientRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.role").value(RoleName.CLIENT.name()))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(userHandler, times(1)).createClient(any(CreateClientRequestDto.class));
    }

    @Test
    void shouldReturnBadRequestWhenClientEmailIsMissing() throws Exception {

        CreateClientRequestDto clientRequest = buildClientRequest();
        clientRequest.setEmail(null);

        mockMvc.perform(post(CREATE_CLIENT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("email: Email is required"));

        verifyNoInteractions(userHandler);
    }

    @Test
    void shouldReturnConflictWhenClientDocumentAlreadyExists() throws Exception {

        when(userHandler.createClient(any(CreateClientRequestDto.class)))
                .thenThrow(new UserAlreadyExistsException("A user with this document number already exists"));

        mockMvc.perform(post(CREATE_CLIENT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildClientRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.message").value("A user with this document number already exists"));
    }

    private CreateClientRequestDto buildClientRequest() {

        CreateClientRequestDto clientRequest = new CreateClientRequestDto();
        clientRequest.setFirstName("Laura");
        clientRequest.setLastName("Martinez");
        clientRequest.setDocumentNumber("1094555666");
        clientRequest.setPhone("+573005556677");
        clientRequest.setEmail("laura@example.com");
        clientRequest.setPassword("SecurePass123!");
        return clientRequest;
    }

    private void assertEmployeeCreationFails(RuntimeException failure, int expectedStatus) throws Exception {

        when(userHandler.createEmployee(any(CreateEmployeeRequestDto.class))).thenThrow(failure);

        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(buildEmployeeRequest())))
                .andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.statusCode").value(expectedStatus))
                .andExpect(jsonPath("$.message").value(failure.getMessage()));
    }

    private CreateEmployeeRequestDto buildEmployeeRequest() {

        CreateEmployeeRequestDto employeeRequest = new CreateEmployeeRequestDto();
        employeeRequest.setFirstName("Pedro");
        employeeRequest.setLastName("Gomez");
        employeeRequest.setDocumentNumber("1094000111");
        employeeRequest.setPhone("+573001112233");
        employeeRequest.setEmail("pedro@example.com");
        employeeRequest.setPassword("SecurePass123!");
        employeeRequest.setRestaurantId(3L);
        return employeeRequest;
    }
}