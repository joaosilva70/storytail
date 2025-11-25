package com.storytail.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storytail.user.model.dto.UserRegistrationDto;
import com.storytail.user.model.enums.UserType;
import com.storytail.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUserType(UserType.MOTHER);
        dto.setName("Jane Doe");
        dto.setEmail("jane@example.com");
        dto.setPhone("+351919876543");
        dto.setPassword("SecurePass123");
        dto.setPasswordConfirmation("SecurePass123");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").exists())
                .andExpect(jsonPath("$.name").value("Jane Doe"))
                .andExpect(jsonPath("$.email").value("jane@example.com"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturnErrorWhenEmailAlreadyExists() throws Exception {
        // First registration
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUserType(UserType.FATHER);
        dto.setName("John Doe");
        dto.setEmail("duplicate@example.com");
        dto.setPhone("+351912345678");
        dto.setPassword("Password123");
        dto.setPasswordConfirmation("Password123");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        // Second registration with same email
        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"));
    }

    @Test
    void shouldReturnErrorWhenPasswordsDoNotMatch() throws Exception {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUserType(UserType.MOTHER);
        dto.setName("Jane Doe");
        dto.setEmail("jane@example.com");
        dto.setPhone("+351919876543");
        dto.setPassword("Password123");
        dto.setPasswordConfirmation("DifferentPassword");

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturnErrorWhenValidationFails() throws Exception {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUserType(UserType.FATHER);
        dto.setName("Jo"); // Too short
        dto.setEmail("invalid-email"); // Invalid format
        dto.setPassword("123"); // Too short

        mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
    }
}