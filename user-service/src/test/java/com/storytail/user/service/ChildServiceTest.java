package com.storytail.user.service;

import com.storytail.user.exception.ChildNotFoundException;
import com.storytail.user.exception.ConditionalFieldMissingException;
import com.storytail.user.exception.InvalidAgeException;
import com.storytail.user.exception.UserNotFoundException;
import com.storytail.user.model.dto.ChildRegistrationDto;
import com.storytail.user.model.dto.ChildResponseDto;
import com.storytail.user.model.entity.Child;
import com.storytail.user.model.entity.User;
import com.storytail.user.model.enums.*;
import com.storytail.user.repository.ChildRepository;
import com.storytail.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChildServiceTest {

    @Mock
    private ChildRepository childRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ChildService childService;

    private User testUser;
    private ChildRegistrationDto validDto;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setName("John Doe");
        testUser.setEmail("john@example.com");

        validDto = new ChildRegistrationDto();
        validDto.setName("Sofia");
        validDto.setAge(6);
        validDto.setSpecialNeeds(SpecialNeeds.NONE);
        validDto.setDesiredLesson("Learn about empathy and respect");
        validDto.setSpecialInterests("Animals, nature");
        validDto.setStoryStyle(StoryStyle.ANIME);
        validDto.setReadingDevice(ReadingDevice.TABLET);
        validDto.setPhotoUrl("https://example.com/photo.jpg");
    }

    @Test
    void shouldRegisterChildSuccessfully() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(childRepository.save(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(101L);
            return child;
        });

        // When
        ChildResponseDto response = childService.registerChild(1L, validDto);

        // Then
        assertNotNull(response);
        assertEquals(101L, response.getChildId());
        assertEquals("Sofia", response.getName());
        assertEquals(6, response.getAge());
        verify(childRepository, times(1)).save(any(Child.class));
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UserNotFoundException.class, () -> {
            childService.registerChild(999L, validDto);
        });
        verify(childRepository, never()).save(any(Child.class));
    }

    @Test
    void shouldThrowExceptionWhenAgeIsInvalid() {
        // Given
        validDto.setAge(2); // Invalid age
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(InvalidAgeException.class, () -> {
            childService.registerChild(1L, validDto);
        });
        verify(childRepository, never()).save(any(Child.class));
    }

    @Test
    void shouldThrowExceptionWhenADHDTypeIsMissing() {
        // Given
        validDto.setSpecialNeeds(SpecialNeeds.ADHD);
        validDto.setAdhdType(null); // Missing required field
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When & Then
        assertThrows(ConditionalFieldMissingException.class, () -> {
            childService.registerChild(1L, validDto);
        });
        verify(childRepository, never()).save(any(Child.class));
    }

    @Test
    void shouldRegisterChildWithADHDSuccessfully() {
        // Given
        validDto.setSpecialNeeds(SpecialNeeds.ADHD);
        validDto.setAdhdType(ADHDType.COMBINED);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(childRepository.save(any(Child.class))).thenAnswer(invocation -> {
            Child child = invocation.getArgument(0);
            child.setId(102L);
            return child;
        });

        // When
        ChildResponseDto response = childService.registerChild(1L, validDto);

        // Then
        assertNotNull(response);
        assertEquals(SpecialNeeds.ADHD, response.getSpecialNeeds());
        assertEquals(ADHDType.COMBINED, response.getAdhdType());
        verify(childRepository, times(1)).save(any(Child.class));
    }

    @Test
    void shouldThrowExceptionWhenChildNotFound() {
        // Given
        when(childRepository.findByUserIdAndId(1L, 999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ChildNotFoundException.class, () -> {
            childService.getChildById(1L, 999L);
        });
    }
}