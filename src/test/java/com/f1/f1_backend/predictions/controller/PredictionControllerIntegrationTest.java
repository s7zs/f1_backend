package com.f1.f1_backend.predictions.controller;

import com.f1.f1_backend.live.service.LiveDataService;
import com.f1.f1_backend.predictions.repository.PredictionRepository;
import com.f1.f1_backend.users.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link PredictionController}.
 *
 * Predictions are protected — every request requires a valid JWT.
 * Each test that needs auth calls registerAndGetToken() to obtain a real token
 * via the /f1/auth/register endpoint before making the predictions request.
 *
 * Test plan (6 tests):
 *   1. POST /f1/predictions/race    — authenticated → 201 with prediction DTO
 *   2. POST /f1/predictions/race    — unauthenticated → 401
 *   3. POST /f1/predictions/pitstop — authenticated → 201 with prediction DTO
 *   4. POST /f1/predictions/pitstop — missing required field → 400
 *   5. GET  /f1/predictions/my      — authenticated → 200 with user's predictions
 *   6. GET  /f1/predictions/my      — unauthenticated → 401
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PredictionControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired PredictionRepository predictionRepo;
    @Autowired UserRepository userRepository;

    // ObjectMapper is not a Spring-managed bean in Boot 4 @SpringBootTest context —
    // instantiate directly. We only need basic Map→JSON serialisation here.
    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean LiveDataService liveDataService;

    @AfterEach
    void cleanUp() {
        predictionRepo.deleteAll();
        userRepository.deleteAll();
    }

    // ── Test 1 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/predictions/race — authenticated user gets 201 with prediction DTO")
    void submitRacePrediction_authenticated_returns201() throws Exception {
        String token = registerAndGetToken("perez", "checo@redbull.com", "Password123!");

        mockMvc.perform(post("/f1/predictions/race")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("raceId", 1L, "predictedDriverId", 33L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.predictionType").value("RACE"))
                .andExpect(jsonPath("$.raceId").value(1))
                .andExpect(jsonPath("$.predictedDriverId").value(33));
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/predictions/race — unauthenticated request returns 401")
    void submitRacePrediction_unauthenticated_returns401() throws Exception {
        mockMvc.perform(post("/f1/predictions/race")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("raceId", 1L, "predictedDriverId", 33L))))
                .andExpect(status().isUnauthorized());
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/predictions/pitstop — authenticated user gets 201 with prediction DTO")
    void submitPitstopPrediction_authenticated_returns201() throws Exception {
        String token = registerAndGetToken("sainz", "carlos@ferrari.com", "Password123!");

        mockMvc.perform(post("/f1/predictions/pitstop")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("raceId", 1L, "driverId", 55L, "predictedLap", 28))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.predictionType").value("PITSTOP"))
                .andExpect(jsonPath("$.predictedPitstopLap").value(28))
                .andExpect(jsonPath("$.predictedDriverId").value(55));
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /f1/predictions/pitstop — missing predictedLap returns 400")
    void submitPitstopPrediction_missingRequiredField_returns400() throws Exception {
        String token = registerAndGetToken("leclerc", "charles@ferrari.com", "Password123!");

        // predictedLap is omitted — @NotNull validation must trigger 400
        mockMvc.perform(post("/f1/predictions/pitstop")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("raceId", 1L, "driverId", 16L))))
                .andExpect(status().isBadRequest());
    }

    // ── Test 5 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/predictions/my — authenticated user gets 200 with their predictions")
    void getMyPredictions_authenticated_returns200() throws Exception {
        String token = registerAndGetToken("norris", "lando@mclaren.com", "Password123!");

        // Submit a prediction first
        mockMvc.perform(post("/f1/predictions/race")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("raceId", 5L, "predictedDriverId", 4L))))
                .andExpect(status().isCreated());

        // Retrieve it
        mockMvc.perform(get("/f1/predictions/my")
                        .header("Authorization", "Bearer " + token)
                        .param("raceId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].predictionType").value("RACE"))
                .andExpect(jsonPath("$[0].raceId").value(5));
    }

    // ── Test 6 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/predictions/my — unauthenticated request returns 401")
    void getMyPredictions_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/f1/predictions/my").param("raceId", "1"))
                .andExpect(status().isUnauthorized());
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    /**
     * Registers a new user and returns the JWT token from the response body.
     * Uses a unique email per test to avoid conflicts.
     */
    private String registerAndGetToken(String username, String email, String password)
            throws Exception {
        MvcResult result = mockMvc.perform(post("/f1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("username", username, "email", email, "password", password))))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("token").asText();
    }
}
