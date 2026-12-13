package com.pragma.users.infrastructure.configuration;

import com.pragma.users.infrastructure.output.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.output.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.output.jpa.repository.IRoleRepository;
import com.pragma.users.infrastructure.output.jpa.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminSeederConfigurationTest {

    private static final String ADMIN_EMAIL = "admin@plazoleta.com";
    private static final String ADMIN_PASSWORD = "Admin123*";
    private static final String ADMIN_ROLE = "ADMIN";

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IRoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private final AdminSeederConfiguration adminSeederConfiguration = new AdminSeederConfiguration();

    @Test
    void shouldCreateAdminWithEncodedPasswordWhenAdminDoesNotExist() throws Exception {
        RoleEntity adminRole = new RoleEntity(1L, ADMIN_ROLE, "Platform administrator");
        when(userRepository.existsByEmail(ADMIN_EMAIL)).thenReturn(false);
        when(roleRepository.findByName(ADMIN_ROLE)).thenReturn(Optional.of(adminRole));
        when(passwordEncoder.encode(ADMIN_PASSWORD)).thenReturn("encodedPassword");

        runSeeder();

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());
        UserEntity savedAdmin = userCaptor.getValue();
        assertEquals(ADMIN_EMAIL, savedAdmin.getEmail());
        assertEquals("encodedPassword", savedAdmin.getPassword());
        assertEquals(adminRole, savedAdmin.getRole());
    }

    @Test
    void shouldNotCreateAdminWhenAdminAlreadyExists() throws Exception {
        when(userRepository.existsByEmail(ADMIN_EMAIL)).thenReturn(true);

        runSeeder();

        verify(userRepository, never()).save(any());
        verifyNoInteractions(roleRepository, passwordEncoder);
    }

    @Test
    void shouldThrowExceptionWhenAdminRoleDoesNotExist() {
        when(userRepository.existsByEmail(ADMIN_EMAIL)).thenReturn(false);
        when(roleRepository.findByName(ADMIN_ROLE)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, this::runSeeder);

        verify(userRepository, never()).save(any());
    }

    private void runSeeder() throws Exception {
        adminSeederConfiguration
                .seedAdmin(userRepository, roleRepository, passwordEncoder, ADMIN_EMAIL, ADMIN_PASSWORD)
                .run(new DefaultApplicationArguments());
    }
}