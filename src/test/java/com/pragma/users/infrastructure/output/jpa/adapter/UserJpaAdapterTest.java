package com.pragma.users.infrastructure.output.jpa.adapter;

import com.pragma.users.domain.model.User;
import com.pragma.users.infrastructure.output.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.output.jpa.mapper.IUserEntityMapper;
import com.pragma.users.infrastructure.output.jpa.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserJpaAdapterTest {

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IUserEntityMapper userEntityMapper;

    @InjectMocks
    private UserJpaAdapter userJpaAdapter;

    @Test
    void shouldSaveUserSuccessfully() {
        User inputUser = new User();
        inputUser.setEmail("owner@gmail.com");

        UserEntity mappedEntity = new UserEntity();
        mappedEntity.setEmail("owner@gmail.com");

        UserEntity savedEntity = new UserEntity();
        savedEntity.setId(1L);
        savedEntity.setEmail("owner@gmail.com");

        User expectedUser = new User();
        expectedUser.setId(1L);
        expectedUser.setEmail("owner@gmail.com");

        when(userEntityMapper.toEntity(inputUser)).thenReturn(mappedEntity);
        when(userRepository.save(mappedEntity)).thenReturn(savedEntity);
        when(userEntityMapper.toUser(savedEntity)).thenReturn(expectedUser);

        User actualUser = userJpaAdapter.saveUser(inputUser);

        assertNotNull(actualUser);
        assertEquals(1L, actualUser.getId());
        verify(userRepository, times(1)).save(mappedEntity);
    }

    @Test
    void shouldCheckIfEmailExists() {
        String email = "owner@gmail.com";
        when(userRepository.existsByEmail(email)).thenReturn(true);

        boolean exists = userJpaAdapter.existsByEmail(email);

        assertTrue(exists);
        verify(userRepository, times(1)).existsByEmail(email);
    }

    @Test
    void shouldCheckIfDocumentNumberExists() {
        String documentNumber = "1094045411";
        when(userRepository.existsByDocumentNumber(documentNumber)).thenReturn(false);

        boolean exists = userJpaAdapter.existsByDocumentNumber(documentNumber);

        assertFalse(exists);
        verify(userRepository, times(1)).existsByDocumentNumber(documentNumber);
    }

    @Test
    void shouldReturnUserWhenIdExists() {

        UserEntity entity = new UserEntity();
        entity.setId(1L);
        entity.setEmail("owner@gmail.com");

        User expectedUser = new User();
        expectedUser.setId(1L);
        expectedUser.setEmail("owner@gmail.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(userEntityMapper.toUser(entity)).thenReturn(expectedUser);

        Optional<User> result = userJpaAdapter.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void shouldReturnEmptyOptionalWhenIdDoesNotExist() {

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<User> result = userJpaAdapter.findById(99L);

        assertTrue(result.isEmpty());
        verify(userEntityMapper, never()).toUser(any());
    }

    @Test
    void shouldReturnUserWhenEmailExists() {
        UserEntity entity = new UserEntity();
        entity.setEmail("owner@gmail.com");

        User expectedUser = new User();
        expectedUser.setEmail("owner@gmail.com");

        when(userRepository.findByEmail("owner@gmail.com")).thenReturn(Optional.of(entity));
        when(userEntityMapper.toUser(entity)).thenReturn(expectedUser);

        Optional<User> result = userJpaAdapter.findByEmail("owner@gmail.com");

        assertTrue(result.isPresent());
        assertEquals("owner@gmail.com", result.get().getEmail());
    }

    @Test
    void shouldReturnEmptyOptionalWhenEmailDoesNotExist() {
        when(userRepository.findByEmail("missing@gmail.com")).thenReturn(Optional.empty());

        Optional<User> result = userJpaAdapter.findByEmail("missing@gmail.com");

        assertTrue(result.isEmpty());
        verify(userEntityMapper, never()).toUser(any());
    }
}