package com.storytail.user.service;

import com.storytail.user.exception.PasswordMismatchException;
import com.storytail.user.exception.UserAlreadyExistsException;
import com.storytail.user.exception.UserNotFoundException;
import com.storytail.user.model.dto.UserRegistrationDto;
import com.storytail.user.model.dto.UserResponseDto;
import com.storytail.user.model.dto.UserUpdateDto;
import com.storytail.user.model.entity.User;
import com.storytail.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDto register(UserRegistrationDto dto) {
        log.debug("Starting user registration for email: {}", dto.getEmail());

        if (userRepository.existsByEmail(dto.getEmail())) {
            log.warn("Registration failed: email already exists - {}", dto.getEmail());
            throw new UserAlreadyExistsException("A user with this email already exists.");
        }

        if (!dto.getPassword().equals(dto.getPasswordConfirmation())) {
            log.warn("Registration failed: passwords do not match for email - {}", dto.getEmail());
            throw new PasswordMismatchException("Password and password confirmation do not match.");
        }

        User user = new User();
        user.setUserType(dto.getUserType());
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        UserResponseDto response = new UserResponseDto();
        response.setUserId(savedUser.getId());
        response.setUserType(savedUser.getUserType());
        response.setName(savedUser.getName());
        response.setEmail(savedUser.getEmail());
        response.setPhone(savedUser.getPhone());
        response.setCreatedAt(savedUser.getCreatedAt());
        response.setMessage("Registration completed successfully. Welcome to StoryTail!");

        return response;
    }

    /**
     * Get user by ID with authorization check
     */
    @Transactional(readOnly = true)
    public UserResponseDto getUserById(Long userId, Long authenticatedUserId) {
        log.debug("Fetching user with ID: {}", userId);

        if (!userId.equals(authenticatedUserId)) {
            log.warn("User {} attempted to access user {} profile", authenticatedUserId, userId);
            throw new UserNotFoundException("User not found.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        Long childrenCount = user.getChildren() != null ? (long) user.getChildren().size() : 0L;
        log.info("User found: {} (ID: {})", user.getEmail(), user.getId());

        UserResponseDto response = new UserResponseDto();
        response.setUserId(user.getId());
        response.setUserType(user.getUserType());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setCreatedAt(user.getCreatedAt());
        response.setMessage("Total children: " + childrenCount);

        return response;
    }

    /**
     * Update user profile with authorization check
     */
    @Transactional
    public UserResponseDto updateUser(Long userId, UserUpdateDto dto, Long authenticatedUserId) {
        log.debug("Updating user with ID: {}", userId);

        if (!userId.equals(authenticatedUserId)) {
            log.warn("User {} attempted to update user {}", authenticatedUserId, userId);
            throw new UserNotFoundException("User not found.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName());
        }
        if (dto.getPhone() != null && !dto.getPhone().isBlank()) {
            user.setPhone(dto.getPhone());
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {} (ID: {})", updatedUser.getEmail(), updatedUser.getId());

        UserResponseDto response = new UserResponseDto();
        response.setUserId(updatedUser.getId());
        response.setUserType(updatedUser.getUserType());
        response.setName(updatedUser.getName());
        response.setEmail(updatedUser.getEmail());
        response.setPhone(updatedUser.getPhone());
        response.setCreatedAt(updatedUser.getCreatedAt());
        response.setMessage("User profile updated successfully.");

        return response;
    }

    /**
     * Delete user account with authorization check
     */
    @Transactional
    public void deleteUser(Long userId, Long authenticatedUserId) {
        log.debug("Deleting user with ID: {}", userId);

        if (!userId.equals(authenticatedUserId)) {
            log.warn("User {} attempted to delete user {}", authenticatedUserId, userId);
            throw new UserNotFoundException("User not found.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        userRepository.delete(user);
        log.info("User deleted successfully: {} (ID: {})", user.getEmail(), user.getId());
    }
}
