package com.pragma.users.infrastructure.output.jpa.adapter;

import com.pragma.users.domain.model.Role;
import com.pragma.users.domain.util.DomainConstants;
import com.pragma.users.infrastructure.output.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.output.jpa.mapper.IRoleEntityMapper;
import com.pragma.users.infrastructure.output.jpa.repository.IRoleRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleJpaAdapterTest {

    @Mock
    private IRoleRepository roleRepository;

    @Mock
    private IRoleEntityMapper roleEntityMapper;

    @InjectMocks
    private RoleJpaAdapter roleJpaAdapter;

    @Test
    void shouldReturnRoleWhenRoleNameExists(){

        RoleEntity roleEntity = new RoleEntity(2L, DomainConstants.OWNER_ROLE_NAME, "Restaurant owner");
        Role expectedRole = new Role(2L, DomainConstants.OWNER_ROLE_NAME, "Restaurant owner");

        when(roleRepository.findByName(DomainConstants.OWNER_ROLE_NAME)).thenReturn(Optional.of(roleEntity));

        when(roleEntityMapper.toRole(roleEntity)).thenReturn(expectedRole);

        Optional<Role> result = roleJpaAdapter.findByName(DomainConstants.OWNER_ROLE_NAME);

        assertTrue(result.isPresent());
        assertEquals(DomainConstants.OWNER_ROLE_NAME, result.get().getName());
        verify(roleRepository, times(1)).findByName(DomainConstants.OWNER_ROLE_NAME);
        verify(roleEntityMapper, times(1)).toRole(roleEntity);
    }

    @Test
    void shouldReturnEmptyOptionalWhenRoleNameDoesNotExist(){

        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        Optional<Role> result = roleJpaAdapter.findByName("UNKNOWN");

        assertTrue(result.isEmpty());
        verify(roleEntityMapper, never()).toRole(any());
    }
}