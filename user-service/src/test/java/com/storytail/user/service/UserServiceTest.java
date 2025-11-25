package com.storytail.user.service;

import com.storytail.user.exception.PasswordMismatchException;
import com.storytail.user.exception.UserAlreadyExistsException;
import com.storytail.user.model.dto.UserRegistrationDto;
import com.storytail.user.model.dto.UserResponseDto;
import com.storytail.user.model.entity.User;
import com.storytail.user.model.enums.UserType;
import com.storytail.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserRegistrationDto validDto;

    @BeforeEach
    void setUp() {
        validDto = new UserRegistrationDto();
        validDto.setUserType(UserType.FATHER);
        validDto.setName("John Doe");
        validDto.setEmail("john@example.com");
        validDto.setPhone("+351912345678");
        validDto.setPassword("Password123");
        validDto.setPasswordConfirmation("Password123");
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        // Given
        when(userRepository.existsByEmail(validDto.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        // When
        UserResponseDto response = userService.register(validDto);

        // Then
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("John Doe", response.getName());
        assertEquals("john@example.com", response.getEmail());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        // Given
        when(userRepository.existsByEmail(validDto.getEmail())).thenReturn(true);

        // When & Then
        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.register(validDto);
        });
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenPasswordsDoNotMatch() {
        // Given
        validDto.setPasswordConfirmation("DifferentPassword");
        when(userRepository.existsByEmail(validDto.getEmail())).thenReturn(false);

        // When & Then
        assertThrows(PasswordMismatchException.class, () -> {
            userService.register(validDto);
        });
        verify(userRepository, never()).save(any(User.class));
    }
}