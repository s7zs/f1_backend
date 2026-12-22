package com.f1.f1_backend.teams.controller;

import com.f1.f1_backend.drivers.models.Driver;
import com.f1.f1_backend.drivers.repository.DriverRepository;
import com.f1.f1_backend.live.service.LiveDataService;
import com.f1.f1_backend.teams.models.DriverTeamSeason;
import com.f1.f1_backend.teams.models.Team;
import com.f1.f1_backend.teams.repository.TeamRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link TeamController}.
 *
 * Test plan (8 tests):
 *   1.  GET /f1/teams?year=2025   — returns teams active in that season
 *   2.  GET /f1/teams?year=1900   — empty list for year with no teams
 *   3.  GET /f1/teams             — defaults to year 2025
 *   4.  GET /f1/teams             — public endpoint, no auth needed
 *   5.  GET /f1/teams/{id}        — 200 with team DTO for existing id
 *   6.  GET /f1/teams/999999      — 404 for unknown id
 *   7.  GET /f1/teams/{id}        — DTO teamColour is normalised with leading '#'
 *   8.  GET /f1/teams/{id}        — DTO contains fullName, shortName, nationality, logoUrl
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TeamControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired TeamRepository teamRepo;
    @Autowired DriverRepository driverRepo;

    @MockitoBean LiveDataService liveDataService;

    private Team team;

    @BeforeEach
    void setUp() {
        // Save team first (no DTS yet)
        team = teamRepo.save(Team.builder()
                .name("Ferrari")
                .shortName("FER")
                .teamColour("E8002D")   // no # — DTO must normalise
                .baseCountry("Italy")
                .logoUrl("https://img.example.com/ferrari.png")
                .yearFounded(1947)
                .championshipsWon(16)
                .build());

        // Wire a driver to give the team a 2025 season entry (required by findBySeasonYear)
        Driver driver = Driver.builder()
                .firstName("Charles").lastName("Leclerc")
                .nationality("Monegasque")
                .nameAcronym("LEC")
                .build();

        DriverTeamSeason dts = DriverTeamSeason.builder()
                .driver(driver)
                .team(team)
                .seasonYear(2025)
                .carNumber(16)
                .build();

        driver.setTeamSeasons(List.of(dts));
        driverRepo.save(driver);   // cascade saves DTS via Driver
    }

    @AfterEach
    void cleanUp() {
        driverRepo.deleteAll();
        teamRepo.deleteAll();
    }

    // ── Test 1 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams?year=2025 returns teams active in that season")
    void getTeams_validYear_returnsList() throws Exception {
        mockMvc.perform(get("/f1/teams").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].fullName").value("Ferrari"));
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams?year=1900 returns empty list for year with no teams")
    void getTeams_yearWithNoTeams_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/f1/teams").param("year", "1900"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams without year param defaults to 2025")
    void getTeams_noYearParam_defaultsTo2025() throws Exception {
        mockMvc.perform(get("/f1/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Ferrari"));
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams is public — no Authorization header required")
    void getTeams_publicEndpoint_noAuthRequired() throws Exception {
        mockMvc.perform(get("/f1/teams").param("year", "2025"))
                .andExpect(status().isOk());
    }

    // ── Test 5 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams/{id} returns 200 with team DTO for existing id")
    void getTeam_existingId_returns200() throws Exception {
        mockMvc.perform(get("/f1/teams/{id}", team.getTeamId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(team.getTeamId()))
                .andExpect(jsonPath("$.fullName").value("Ferrari"));
    }

    // ── Test 6 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams/999999 returns 404 when team does not exist")
    void getTeam_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/f1/teams/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    // ── Test 7 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams/{id} DTO teamColour is normalised with leading '#'")
    void getTeam_teamColourGetsHashPrefix() throws Exception {
        mockMvc.perform(get("/f1/teams/{id}", team.getTeamId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamColour").value(startsWith("#")));
    }

    // ── Test 8 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/teams/{id} DTO contains all core fields")
    void getTeam_dtoContainsAllCoreFields() throws Exception {
        mockMvc.perform(get("/f1/teams/{id}", team.getTeamId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ferrari"))
                .andExpect(jsonPath("$.shortName").value("FER"))
                .andExpect(jsonPath("$.nationality").value("Italy"))
                .andExpect(jsonPath("$.logoUrl").value("https://img.example.com/ferrari.png"));
    }
}
