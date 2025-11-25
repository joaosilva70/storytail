package com.storytail.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storytail.user.model.dto.ChildRegistrationDto;
import com.storytail.user.model.dto.UserRegistrationDto;
import com.storytail.user.model.enums.*;
import com.storytail.user.repository.ChildRepository;
import com.storytail.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChildControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChildRepository childRepository;

    private Long testUserId;

    @BeforeEach
    void setUp() throws Exception {
        childRepository.deleteAll();
        userRepository.deleteAll();

        // Create test user
        UserRegistrationDto userDto = new UserRegistrationDto();
        userDto.setUserType(UserType.FATHER);
        userDto.setName("Test User");
        userDto.setEmail("testuser@example.com");
        userDto.setPhone("+351912345678");
        userDto.setPassword("Password123");
        userDto.setPasswordConfirmation("Password123");

        MvcResult result = mockMvc.perform(post("/api/users/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        testUserId = objectMapper.readTree(responseBody).get("userId").asLong();
    }

    @Test
    void shouldRegisterChildSuccessfully() throws Exception {
        ChildRegistrationDto dto = new ChildRegistrationDto();
        dto.setName("Sofia");
        dto.setAge(6);
        dto.setSpecialNeeds(SpecialNeeds.NONE);
        dto.setDesiredLesson("Learn about empathy and kindness");
        dto.setSpecialInterests("Animals, drawing");
        dto.setStoryStyle(StoryStyle.ANIME);
        dto.setReadingDevice(ReadingDevice.TABLET);
        dto.setPhotoUrl("https://example.com/sofia.jpg");

        mockMvc.perform(post("/api/users/" + testUserId + "/children")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.childId").exists())
                .andExpect(jsonPath("$.name").value("Sofia"))
                .andExpect(jsonPath("$.age").value(6))
                .andExpect(jsonPath("$.specialNeeds").value("NONE"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldRegisterChildWithADHD() throws Exception {
        ChildRegistrationDto dto = new ChildRegistrationDto();
        dto.setName("Miguel");
        dto.setAge(8);
        dto.setSpecialNeeds(SpecialNeeds.ADHD);
        dto.setAdhdType(ADHDType.COMBINED);
        dto.setDesiredLesson("Learn about focus and concentration");
        dto.setSpecialInterests("Sports, video games");
        dto.setStoryStyle(StoryStyle.CARTOON);
        dto.setReadingDevice(ReadingDevice.PHONE);
        dto.setPhotoUrl("https://example.com/miguel.jpg");

        mockMvc.perform(post("/api/users/" + testUserId + "/children")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.specialNeeds").value("ADHD"))
                .andExpect(jsonPath("$.adhdType").value("COMBINED"));
    }

    @Test
    void shouldReturnErrorWhenADHDTypeIsMissing() throws Exception {
        ChildRegistrationDto dto = new ChildRegistrationDto();
        dto.setName("Test Child");
        dto.setAge(7);
        dto.setSpecialNeeds(SpecialNeeds.ADHD);
        // Missing adhdType
        dto.setDesiredLesson("Some lesson here");
        dto.setStoryStyle(StoryStyle.ANIME);
        dto.setReadingDevice(ReadingDevice.TABLET);
        dto.setPhotoUrl("https://example.com/photo.jpg");

        mockMvc.perform(post("/api/users/" + testUserId + "/children")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturnErrorWhenAgeIsInvalid() throws Exception {
        ChildRegistrationDto dto = new ChildRegistrationDto();
        dto.setName("Young Child");
        dto.setAge(2); // Too young
        dto.setSpecialNeeds(SpecialNeeds.NONE);
        dto.setDesiredLesson("Some lesson here");
        dto.setStoryStyle(StoryStyle.ANIME);
        dto.setReadingDevice(ReadingDevice.TABLET);
        dto.setPhotoUrl("https://example.com/photo.jpg");

        mockMvc.perform(post("/api/users/" + testUserId + "/children")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldListChildren() throws Exception {
        // Register a child first
        ChildRegistrationDto dto = new ChildRegistrationDto();
        dto.setName("Sofia");
        dto.setAge(6);
        dto.setSpecialNeeds(SpecialNeeds.NONE);
        dto.setDesiredLesson("Learn about empathy");
        dto.setStoryStyle(StoryStyle.ANIME);
        dto.setReadingDevice(ReadingDevice.TABLET);
        dto.setPhotoUrl("https://example.com/sofia.jpg");

        mockMvc.perform(post("/api/users/" + testUserId + "/children")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        // List children
        mockMvc.perform(get("/api/users/" + testUserId + "/children"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Sofia"));
    }

    @Test
    void shouldDeleteChild() throws Exception {
        // Register a child first
        ChildRegistrationDto dto = new ChildRegistrationDto();
        dto.setName("To Delete");
        dto.setAge(6);
        dto.setSpecialNeeds(SpecialNeeds.NONE);
        dto.setDesiredLesson("Test lesson");
        dto.setStoryStyle(StoryStyle.ANIME);
        dto.setReadingDevice(ReadingDevice.TABLET);
        dto.setPhotoUrl("https://example.com/photo.jpg");

        MvcResult result = mockMvc.perform(post("/api/users/" + testUserId + "/children")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Long childId = objectMapper.readTree(responseBody).get("childId").asLong();

        // Delete child
        mockMvc.perform(delete("/api/users/" + testUserId + "/children/" + childId))
                .andExpect(status().isNoContent());
    }
}