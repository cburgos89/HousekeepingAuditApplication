package com.grainger.dc.housekeepingaudit.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.grainger.dc.housekeepingaudit.dto.request.LoginRequest;
import com.grainger.dc.housekeepingaudit.entity.User;
import com.grainger.dc.housekeepingaudit.enums.Role;
import com.grainger.dc.housekeepingaudit.repository.UserRepository;
import com.grainger.dc.housekeepingaudit.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Create test user
        testUser = new User();
        testUser.setUsername("testuse");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setEmail("test@grainger.com");
        testUser.setRole(Role.SUPERVISOR);
        testUser.setActive(true);
        testUser = userRepository.save(testUser);
    }

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void login_ValidCredentials_ShouldReturnToken() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuse");
        loginRequest.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.username", is("testuse")))
                .andExpect(jsonPath("$.firstName", is("Test")))
                .andExpect(jsonPath("$.lastName", is("User")))
                .andExpect(jsonPath("$.role", is("SUPERVISOR")));
    }

    @Test
    @DisplayName("Should fail login with invalid password")
    void login_InvalidPassword_ShouldReturnError() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuse");
        loginRequest.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Should fail login with non-existent username")
    void login_NonExistentUser_ShouldReturnError() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("nouser1");
        loginRequest.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Should get current user when authenticated")
    void getCurrentUser_Authenticated_ShouldReturnUser() throws Exception {
        // First, login to get token
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuse");
        loginRequest.setPassword("password123");

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(response).get("token").asText();

        // Then, access /me endpoint
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("testuse")))
                .andExpect(jsonPath("$.email", is("test@grainger.com")));
    }

    @Test
    @DisplayName("Should reject /me endpoint without token")
    void getCurrentUser_NoToken_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should reject /me endpoint with invalid token")
    void getCurrentUser_InvalidToken_ShouldReturn403() throws Exception {
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer invalid.token.here"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Should logout successfully")
    void logout_ShouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Logged out")));
    }
}
