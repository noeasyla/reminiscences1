package com.memoryjournal.authservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.memoryjournal.authservice.model.User;
import com.memoryjournal.authservice.repository.UserRepository;
import com.memoryjournal.common.dto.LoginDTO;
import com.memoryjournal.common.dto.TokenRefreshDTO;
import com.memoryjournal.common.dto.UserRegistrationDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthenticationController.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private static final String TEST_USERNAME = "testuser";
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_PASSWORD = "TestPassword123";
    private static final String TEST_FIRST_NAME = "Test";
    private static final String TEST_LAST_NAME = "User";

    @BeforeEach
    void setUp() {
        // Clean up any existing test users
        userRepository.deleteAll();
    }

    @Test
    void register_ValidData_ReturnsSuccess() throws Exception {
        // Given
        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                TEST_USERNAME,
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.username").value(TEST_USERNAME))
                .andExpect(jsonPath("$.data.email").value(TEST_EMAIL));

        // Verify user was saved in database
        Optional<User> savedUser = userRepository.findByUsername(TEST_USERNAME);
        assertTrue(savedUser.isPresent());
        assertEquals(TEST_EMAIL, savedUser.get().getEmail());
        assertTrue(savedUser.get().isActive());
    }

    @Test
    void register_DuplicateUsername_ReturnsError() throws Exception {
        // Given - create first user
        UserRegistrationDTO firstUser = new UserRegistrationDTO(
                TEST_USERNAME,
                "first@example.com",
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstUser)))
                .andExpect(status().isCreated());

        // When - try to create user with same username
        UserRegistrationDTO duplicateUser = new UserRegistrationDTO(
                TEST_USERNAME,
                "second@example.com",
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        // Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateUser)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_DuplicateEmail_ReturnsError() throws Exception {
        // Given - create first user
        UserRegistrationDTO firstUser = new UserRegistrationDTO(
                "firstuser",
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstUser)))
                .andExpect(status().isCreated());

        // When - try to create user with same email
        UserRegistrationDTO duplicateUser = new UserRegistrationDTO(
                "seconduser",
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        // Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateUser)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_InvalidPassword_ReturnsError() throws Exception {
        // Given - password without uppercase letter
        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                TEST_USERNAME,
                TEST_EMAIL,
                "password123", // Missing uppercase letter
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        // When & Then
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_ValidCredentials_ReturnsTokens() throws Exception {
        // Given - register user first
        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                TEST_USERNAME,
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(status().isCreated());

        // When - login with valid credentials
        LoginDTO loginDTO = new LoginDTO(TEST_USERNAME, TEST_PASSWORD);

        // Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.username").value(TEST_USERNAME));
    }

    @Test
    void login_InvalidPassword_ReturnsError() throws Exception {
        // Given - register user first
        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                TEST_USERNAME,
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(status().isCreated());

        // When - login with wrong password
        LoginDTO loginDTO = new LoginDTO(TEST_USERNAME, "WrongPassword123");

        // Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_NonExistentUser_ReturnsError() throws Exception {
        // Given
        LoginDTO loginDTO = new LoginDTO("nonexistent", TEST_PASSWORD);

        // When & Then
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refreshToken_ValidRefreshToken_ReturnsNewTokens() throws Exception {
        // Given - register and login to get tokens
        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                TEST_USERNAME,
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        String registerResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract refresh token from response
        String refreshToken = extractRefreshToken(registerResponse);

        // When - refresh token
        TokenRefreshDTO refreshDTO = new TokenRefreshDTO(refreshToken);

        // Then
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Token refreshed successfully"))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists());
    }

    @Test
    void refreshToken_InvalidRefreshToken_ReturnsError() throws Exception {
        // Given
        TokenRefreshDTO refreshDTO = new TokenRefreshDTO("invalid.refresh.token");

        // When & Then
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void validateToken_ValidToken_ReturnsTrue() throws Exception {
        // Given - register to get token
        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                TEST_USERNAME,
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        String registerResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract access token from response
        String accessToken = extractAccessToken(registerResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/validate")
                        .param("token", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Token is valid"))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void validateToken_InvalidToken_ReturnsFalse() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/auth/validate")
                        .param("token", "invalid.token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Token is invalid"))
                .andExpect(jsonPath("$.data").value(false));
    }

    @Test
    void getTokenInfo_ValidToken_ReturnsTokenInfo() throws Exception {
        // Given - register to get token
        UserRegistrationDTO registrationDTO = new UserRegistrationDTO(
                TEST_USERNAME,
                TEST_EMAIL,
                TEST_PASSWORD,
                TEST_FIRST_NAME,
                TEST_LAST_NAME
        );

        String registerResponse = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registrationDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extract access token from response
        String accessToken = extractAccessToken(registerResponse);

        // When & Then
        mockMvc.perform(post("/api/auth/token-info")
                        .param("token", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Token information retrieved"))
                .andExpect(jsonPath("$.data.username").value(TEST_USERNAME))
                .andExpect(jsonPath("$.data.remainingTime").isNumber())
                .andExpect(jsonPath("$.data.refreshToken").isBoolean());
    }

    @Test
    void getTokenInfo_InvalidToken_ReturnsError() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/auth/token-info")
                        .param("token", "invalid.token"))
                .andExpect(status().isBadRequest());
    }

    // Helper methods to extract tokens from JSON response
    private String extractAccessToken(String jsonResponse) throws Exception {
        return objectMapper.readTree(jsonResponse)
                .path("data")
                .path("accessToken")
                .asText();
    }

    private String extractRefreshToken(String jsonResponse) throws Exception {
        return objectMapper.readTree(jsonResponse)
                .path("data")
                .path("refreshToken")
                .asText();
    }
}