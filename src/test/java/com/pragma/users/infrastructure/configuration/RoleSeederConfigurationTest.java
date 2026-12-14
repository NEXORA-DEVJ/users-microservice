package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.model.RoleName;
import com.pragma.users.infrastructure.output.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.output.jpa.repository.IRoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleSeederConfigurationTest {

    @Mock
    private IRoleRepository roleRepository;

    private final RoleSeederConfiguration roleSeederConfiguration = new RoleSeederConfiguration();

    @Test
    void shouldCreateEveryRoleWhenNoRoleExists() throws Exception {

        when(roleRepository.findByName(anyString())).thenReturn(Optional.empty());

        runSeeder();

        ArgumentCaptor<RoleEntity> roleCaptor = ArgumentCaptor.forClass(RoleEntity.class);
        verify(roleRepository, times(RoleName.values().length)).save(roleCaptor.capture());
        List<String> savedRoleNames = roleCaptor.getAllValues().stream()
                .map(RoleEntity::getName)
                .toList();
        assertEquals(List.of("ADMIN", "OWNER", "EMPLOYEE", "CLIENT"), savedRoleNames);
    }

    @Test
    void shouldNotCreateRolesWhenTheyAlreadyExist() throws Exception {

        when(roleRepository.findByName(anyString()))
                .thenReturn(Optional.of(new RoleEntity(1L, "ANY", "Any role")));

        runSeeder();

        verify(roleRepository, never()).save(any());
    }

    private void runSeeder() throws Exception {

        roleSeederConfiguration.seedRoles(roleRepository).run(new DefaultApplicationArguments());
    }
}