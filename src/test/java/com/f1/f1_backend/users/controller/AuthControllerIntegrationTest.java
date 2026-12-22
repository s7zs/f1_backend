package com.f1.f1_backend.users.controller;

import com.f1.f1_backend.live.service.LiveDataService;
import com.f1.f1_backend.users.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link AuthController}.
 *
 * Runs against a full Spring context with H2 in-memory DB (profile "test").
 * Each test cleans up via UserRepository.deleteAll() in @AfterEach.
 *
 * Test plan (6 tests):
 *   1. POST /f1/auth/register — valid request → 201 + token in body
 *   2. POST /f1/auth/register — duplicate email → 409 + error message
 *   3. POST /f1/auth/register — invalid email format → 400
 *   4. POST /f1/auth/register — password too short → 400
 *   5. POST /f1/auth/login   — valid credentials → 200 + token in body
 *   6. POST /f1/auth/login   — wrong password → 401 + error message
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;

    // ObjectMapper is not a Spring-managed bean in Boot 4 @SpringBootTest context —
    // instantiate directly. We only need basic Map→JSON serialisation here.
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Prevent external HTTP calls during tests
    @MockitoBean LiveDataService liveDataService;

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    // ── Test 1 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/auth/register — valid request returns 201 with JWT token")
    void register_validRequest_returns201WithToken() throws Exception {
        mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("hamilton", "lewis@mercedes.com", "Password123!")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("lewis@mercedes.com"))
                .andExpect(jsonPath("$.username").value("hamilton"));
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/auth/register — duplicate email returns 409")
    void register_duplicateEmail_returns409() throws Exception {
        // First registration succeeds
        mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("norris", "lando@mclaren.com", "Password123!")))
                .andExpect(status().isCreated());

        // Second registration with same email → conflict
        mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("norris2", "lando@mclaren.com", "Password123!")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value(containsString("Email is already in use")));
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/auth/register — invalid email format returns 400")
    void register_invalidEmail_returns400() throws Exception {
        mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("verstappen", "not-an-email", "Password123!")))
                .andExpect(status().isBadRequest());
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/auth/register — password shorter than 8 chars returns 400")
    void register_shortPassword_returns400() throws Exception {
        mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("leclerc", "charles@ferrari.com", "short")))
                .andExpect(status().isBadRequest());
    }

    // ── Test 5 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/auth/login — valid credentials return 200 with JWT token")
    void login_validCredentials_returns200WithToken() throws Exception {
        // Register first
        mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("sainz", "carlos@ferrari.com", "Password123!")))
                .andExpect(status().isCreated());

        // Then login
        mockMvc.perform(post("/f1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("carlos@ferrari.com", "Password123!")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("carlos@ferrari.com"));
    }

    // ── Test 6 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/auth/login — wrong password returns 401")
    void login_wrongPassword_returns401() throws Exception {
        // Register first
        mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("russell", "george@mercedes.com", "Password123!")))
                .andExpect(status().isCreated());

        // Wrong password
        mockMvc.perform(post("/f1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("george@mercedes.com", "WrongPass99!")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid email or password"));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String registerJson(String username, String email, String password) throws Exception {
        return objectMapper.writeValueAsString(
                Map.of("username", username, "email", email, "password", password));
    }

    private String loginJson(String email, String password) throws Exception {
        return objectMapper.writeValueAsString(Map.of("email", email, "password", password));
    }
}
