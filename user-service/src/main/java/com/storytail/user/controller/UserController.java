package com.storytail.user.controller;

import com.storytail.user.model.dto.*;
import com.storytail.user.service.AuthService;
import com.storytail.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    // ========== PUBLIC ENDPOINTS (No authentication required) ==========

    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRegistrationDto dto) {
        log.info("Received registration request for email: {}", dto.getEmail());
        UserResponseDto response = userService.register(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Login user and get JWT tokens
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody UserLoginDto dto) {
        log.info("Received login request for email: {}", dto.getEmail());
        AuthResponseDto response = authService.login(dto);
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh access token
     */
    @PostMapping("/token/refresh")
    public ResponseEntity<AuthResponseDto> refreshToken(@Valid @RequestBody RefreshTokenDto dto) {
        log.info("Received token refresh request");
        AuthResponseDto response = authService.refreshToken(dto);
        return ResponseEntity.ok(response);
    }

    // ========== PROTECTED ENDPOINTS (Authentication required) ==========

    /**
     * Get current user profile
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(
            @PathVariable Long id,
            Authentication authentication) {

        Long authenticatedUserId = (Long) authentication.getPrincipal();
        log.info("User {} requesting profile for user {}", authenticatedUserId, id);

        UserResponseDto response = userService.getUserById(id, authenticatedUserId);
        return ResponseEntity.ok(response);
    }

    /**
     * Update user profile
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDto dto,
            Authentication authentication) {

        Long authenticatedUserId = (Long) authentication.getPrincipal();
        log.info("User {} requesting to update user {}", authenticatedUserId, id);

        UserResponseDto response = userService.updateUser(id, dto, authenticatedUserId);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete user account
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id,
            Authentication authentication) {

        Long authenticatedUserId = (Long) authentication.getPrincipal();
        log.info("User {} requesting to delete user {}", authenticatedUserId, id);

        userService.deleteUser(id, authenticatedUserId);
        return ResponseEntity.noContent().build();
    }
}