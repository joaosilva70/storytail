package com.storytail.user.service;

import com.storytail.user.exception.ChildNotFoundException;
import com.storytail.user.exception.ConditionalFieldMissingException;
import com.storytail.user.exception.InvalidAgeException;
import com.storytail.user.exception.UserNotFoundException;
import com.storytail.user.model.dto.ChildRegistrationDto;
import com.storytail.user.model.dto.ChildResponseDto;
import com.storytail.user.model.dto.ChildUpdateDto;
import com.storytail.user.model.entity.Child;
import com.storytail.user.model.entity.User;
import com.storytail.user.model.enums.SpecialNeeds;
import com.storytail.user.repository.ChildRepository;
import com.storytail.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChildService {

    private final ChildRepository childRepository;
    private final UserRepository userRepository;

    @Transactional
    public ChildResponseDto registerChild(Long userId, ChildRegistrationDto dto) {
        log.debug("Starting child registration for user ID: {}", userId);

        // Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        // Validate age
        if (dto.getAge() < 3 || dto.getAge() > 12) {
            throw new InvalidAgeException("Age must be between 3 and 12 years.");
        }

        // Validate conditional fields
        validateConditionalFields(dto);

        // Create child entity
        Child child = new Child();
        child.setUser(user);
        child.setName(dto.getName());
        child.setAge(dto.getAge());
        child.setSpecialNeeds(dto.getSpecialNeeds());
        child.setAdhdType(dto.getAdhdType());
        child.setAsdLevel(dto.getAsdLevel());
        child.setDyslexiaLevel(dto.getDyslexiaLevel());
        child.setDesiredLesson(dto.getDesiredLesson());
        child.setSpecialInterests(dto.getSpecialInterests());
        child.setStoryStyle(dto.getStoryStyle());
        child.setReadingDevice(dto.getReadingDevice());
        child.setPhotoUrl(dto.getPhotoUrl());

        Child savedChild = childRepository.save(child);
        log.info("Child registered successfully with ID: {} for user ID: {}", savedChild.getId(), userId);

        return buildChildResponse(savedChild,
                "Child registered successfully! Now we can create amazing stories for " + savedChild.getName() + ".");
    }

    @Transactional(readOnly = true)
    public List<ChildResponseDto> getChildrenByUserId(Long userId) {
        log.debug("Fetching children for user ID: {}", userId);

        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found with ID: " + userId);
        }

        List<Child> children = childRepository.findByUserId(userId);
        log.info("Found {} children for user ID: {}", children.size(), userId);

        return children.stream()
                .map(child -> buildChildResponse(child, null))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ChildResponseDto getChildById(Long userId, Long childId) {
        log.debug("Fetching child ID: {} for user ID: {}", childId, userId);

        Child child = childRepository.findByUserIdAndId(userId, childId)
                .orElseThrow(() -> new ChildNotFoundException(
                        "Child not found with ID: " + childId + " for user ID: " + userId));

        log.info("Child found: {} (ID: {})", child.getName(), child.getId());

        return buildChildResponse(child, null);
    }

    @Transactional
    public ChildResponseDto updateChild(Long userId, Long childId, ChildUpdateDto dto) {
        log.debug("Updating child ID: {} for user ID: {}", childId, userId);

        Child child = childRepository.findByUserIdAndId(userId, childId)
                .orElseThrow(() -> new ChildNotFoundException(
                        "Child not found with ID: " + childId + " for user ID: " + userId));

        // Update fields if provided
        if (dto.getName() != null) {
            child.setName(dto.getName());
        }
        if (dto.getAge() != null) {
            if (dto.getAge() < 3 || dto.getAge() > 12) {
                throw new InvalidAgeException("Age must be between 3 and 12 years.");
            }
            child.setAge(dto.getAge());
        }
        if (dto.getSpecialNeeds() != null) {
            child.setSpecialNeeds(dto.getSpecialNeeds());
            child.setAdhdType(dto.getAdhdType());
            child.setAsdLevel(dto.getAsdLevel());
            child.setDyslexiaLevel(dto.getDyslexiaLevel());

            // Validate conditional fields after update
            validateConditionalFieldsForChild(child);
        }
        if (dto.getDesiredLesson() != null) {
            child.setDesiredLesson(dto.getDesiredLesson());
        }
        if (dto.getSpecialInterests() != null) {
            child.setSpecialInterests(dto.getSpecialInterests());
        }
        if (dto.getStoryStyle() != null) {
            child.setStoryStyle(dto.getStoryStyle());
        }
        if (dto.getReadingDevice() != null) {
            child.setReadingDevice(dto.getReadingDevice());
        }
        if (dto.getPhotoUrl() != null) {
            child.setPhotoUrl(dto.getPhotoUrl());
        }

        Child updatedChild = childRepository.save(child);
        log.info("Child updated successfully: {} (ID: {})", updatedChild.getName(), updatedChild.getId());

        return buildChildResponse(updatedChild, "Child information updated successfully.");
    }

    @Transactional
    public void deleteChild(Long userId, Long childId) {
        log.debug("Deleting child ID: {} for user ID: {}", childId, userId);

        Child child = childRepository.findByUserIdAndId(userId, childId)
                .orElseThrow(() -> new ChildNotFoundException(
                        "Child not found with ID: " + childId + " for user ID: " + userId));

        childRepository.delete(child);
        log.info("Child deleted successfully: {} (ID: {})", child.getName(), child.getId());
    }

    // Helper methods
    private void validateConditionalFields(ChildRegistrationDto dto) {
        if (dto.getSpecialNeeds() == SpecialNeeds.ADHD && dto.getAdhdType() == null) {
            throw new ConditionalFieldMissingException(
                    "For ADHD, you must specify the type: PREDOMINANTLY_INATTENTIVE, PREDOMINANTLY_HYPERACTIVE_IMPULSIVE, or COMBINED.");
        }
        if (dto.getSpecialNeeds() == SpecialNeeds.ASD && dto.getAsdLevel() == null) {
            throw new ConditionalFieldMissingException(
                    "For ASD, you must specify the level: LEVEL_1, LEVEL_2, or LEVEL_3.");
        }
        if (dto.getSpecialNeeds() == SpecialNeeds.DYSLEXIA && dto.getDyslexiaLevel() == null) {
            throw new ConditionalFieldMissingException(
                    "For Dyslexia, you must specify the level: MILD, MODERATE, or SEVERE.");
        }
    }

    private void validateConditionalFieldsForChild(Child child) {
        if (child.getSpecialNeeds() == SpecialNeeds.ADHD && child.getAdhdType() == null) {
            throw new ConditionalFieldMissingException(
                    "For ADHD, you must specify the type: PREDOMINANTLY_INATTENTIVE, PREDOMINANTLY_HYPERACTIVE_IMPULSIVE, or COMBINED.");
        }
        if (child.getSpecialNeeds() == SpecialNeeds.ASD && child.getAsdLevel() == null) {
            throw new ConditionalFieldMissingException(
                    "For ASD, you must specify the level: LEVEL_1, LEVEL_2, or LEVEL_3.");
        }
        if (child.getSpecialNeeds() == SpecialNeeds.DYSLEXIA && child.getDyslexiaLevel() == null) {
            throw new ConditionalFieldMissingException(
                    "For Dyslexia, you must specify the level: MILD, MODERATE, or SEVERE.");
        }
    }

    private ChildResponseDto buildChildResponse(Child child, String message) {
        ChildResponseDto response = new ChildResponseDto();
        response.setChildId(child.getId());
        response.setUserId(child.getUser().getId());
        response.setName(child.getName());
        response.setAge(child.getAge());
        response.setSpecialNeeds(child.getSpecialNeeds());
        response.setAdhdType(child.getAdhdType());
        response.setAsdLevel(child.getAsdLevel());
        response.setDyslexiaLevel(child.getDyslexiaLevel());
        response.setDesiredLesson(child.getDesiredLesson());
        response.setSpecialInterests(child.getSpecialInterests());
        response.setStoryStyle(child.getStoryStyle());
        response.setReadingDevice(child.getReadingDevice());
        response.setPhotoUrl(child.getPhotoUrl());
        response.setCreatedAt(child.getCreatedAt());
        response.setUpdatedAt(child.getUpdatedAt());
        response.setMessage(message);
        return response;
    }
}