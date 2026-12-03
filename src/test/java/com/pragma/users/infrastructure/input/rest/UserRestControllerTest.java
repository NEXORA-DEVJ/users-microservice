package com.pragma.users.infrastructure.input.rest;

import com.pragma.users.application.dto.request.CreateOwnerRequestDto;
import com.pragma.users.application.dto.response.UserResponseDto;
import com.pragma.users.application.handler.IUserHandler;
import com.pragma.users.domain.exception.UnderageUserException;
import com.pragma.users.domain.exception.UserAlreadyExistsException;
import com.pragma.users.domain.exception.UserNotFoundException;
import com.pragma.users.domain.util.DomainConstants;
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
        responseDto.setRole(DomainConstants.OWNER_ROLE_NAME);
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
                .andExpect(jsonPath("$.role").value(DomainConstants.OWNER_ROLE_NAME));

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
                .andExpect(jsonPath("$.role").value(DomainConstants.OWNER_ROLE_NAME));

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
}