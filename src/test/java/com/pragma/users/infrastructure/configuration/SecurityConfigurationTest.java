package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.model.RoleName;
import com.pragma.users.domain.model.User;
import com.pragma.users.domain.spi.ITokenProviderPort;
import com.pragma.users.infrastructure.security.SecurityConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigurationTest {

    private static final String LOGIN_URL = "/api/v1/auth/login";
    private static final String CREATE_OWNER_URL = "/api/v1/users/owner";
    private static final String CREATE_EMPLOYEE_URL = "/api/v1/users/employee";
    private static final String CREATE_CLIENT_URL = "/api/v1/users/client";
    private static final String FIND_USER_URL = "/api/v1/users/{id}";
    private static final String LOGIN_BODY_TEMPLATE = "{\"email\":\"%s\",\"password\":\"%s\"}";
    private static final String EMPTY_BODY = "{}";
    private static final String INVALID_TOKEN = "invalid.token";
    private static final Long USER_ID = 1L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ITokenProviderPort tokenProviderPort;

    @Value("${admin.email}")
    private String adminEmail;

    @Value("${admin.password}")
    private String adminPassword;

    @Test
    void shouldAllowLoginWithoutToken() throws Exception {

        mockMvc.perform(post(LOGIN_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_BODY_TEMPLATE.formatted(adminEmail, adminPassword)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnUnauthorizedWhenCreatingOwnerWithoutToken() throws Exception {

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(SecurityConstants.AUTHENTICATION_REQUIRED_MESSAGE));
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenIsInvalid() throws Exception {

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + INVALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenOwnerTriesToCreateOwner() throws Exception {

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(SecurityConstants.ACCESS_DENIED_MESSAGE));
    }

    @Test
    void shouldLetAdminReachCreateOwnerEndpoint() throws Exception {

        mockMvc.perform(post(CREATE_OWNER_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnUnauthorizedWhenFindingUserWithoutToken() throws Exception {

        mockMvc.perform(get(FIND_USER_URL, USER_ID))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnUnauthorizedWhenCreatingEmployeeWithoutToken() throws Exception {

        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnForbiddenWhenAdminTriesToCreateEmployee() throws Exception {

        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.ADMIN))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLetOwnerReachCreateEmployeeEndpoint() throws Exception {

        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(RoleName.OWNER))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldLetAnyoneReachCreateClientEndpointWithoutToken() throws Exception {

        mockMvc.perform(post(CREATE_CLIENT_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldIgnoreInvalidTokenOnCreateClientEndpoint() throws Exception {

        mockMvc.perform(post(CREATE_CLIENT_URL)
                        .header(HttpHeaders.AUTHORIZATION, SecurityConstants.BEARER_PREFIX + INVALID_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldStillRequireTokenForOtherUserEndpoints() throws Exception {

        mockMvc.perform(post(CREATE_EMPLOYEE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(EMPTY_BODY))
                .andExpect(status().isUnauthorized());
    }

    private String bearerTokenFor(RoleName roleName) {

        User user = new User();
        user.setId(USER_ID);
        user.setRole(new Role(USER_ID, roleName.name(), roleName.getDescription()));
        return SecurityConstants.BEARER_PREFIX + tokenProviderPort.generateToken(user);
    }
}