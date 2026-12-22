package com.f1.f1_backend.drivers.controller;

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
 * Integration tests for {@link DriverController}.
 *
 * Test plan (10 tests):
 *   1.  GET /f1/drivers?year=2025            — returns list with drivers in that season
 *   2.  GET /f1/drivers?year=1900            — empty list for season with no drivers
 *   3.  GET /f1/drivers/season/2025          — same as above via /season/{year} endpoint
 *   4.  GET /f1/drivers                      — defaults to year 2025
 *   5.  GET /f1/drivers                      — public endpoint, no auth needed
 *   6.  GET /f1/drivers/{id}                 — 200 for existing driver
 *   7.  GET /f1/drivers/999999               — 404 for unknown driver
 *   8.  GET /f1/drivers/{id}?year=2025       — DTO contains team and car number from DTS
 *   9.  GET /f1/drivers/{id}?year=1900       — DTO teamName is null when no DTS for year
 *  10.  GET /f1/drivers/{id}                 — DTO teamColour gets '#' prefix normalised
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DriverControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired DriverRepository driverRepo;
    @Autowired TeamRepository teamRepo;

    @MockitoBean LiveDataService liveDataService;

    private Driver driver;
    private Team team;

    @BeforeEach
    void setUp() {
        team = teamRepo.save(Team.builder()
                .name("Red Bull Racing")
                .shortName("RBR")
                .teamColour("3671C6")   // no # — DTO should normalise
                .baseCountry("Austria")
                .build());

        driver = Driver.builder()
                .firstName("Max").lastName("Verstappen")
                .nationality("Dutch")
                .nameAcronym("VER")
                .teamColour("3671C6")
                .build();

        DriverTeamSeason dts = DriverTeamSeason.builder()
                .driver(driver)
                .team(team)
                .seasonYear(2025)
                .carNumber(1)
                .build();

        driver.setTeamSeasons(List.of(dts));
        driver = driverRepo.save(driver);
    }

    @AfterEach
    void cleanUp() {
        driverRepo.deleteAll();
        teamRepo.deleteAll();
    }

    // ── Test 1 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers?year=2025 returns drivers for that season")
    void getAllDrivers_validYear_returnsList() throws Exception {
        mockMvc.perform(get("/f1/drivers").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].fullName").value("Max Verstappen"));
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers?year=1900 returns empty list for year with no drivers")
    void getAllDrivers_yearWithNoDrivers_returnsEmpty() throws Exception {
        mockMvc.perform(get("/f1/drivers").param("year", "1900"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers/season/2025 returns drivers for that season")
    void getDriversBySeason_validYear_returnsList() throws Exception {
        mockMvc.perform(get("/f1/drivers/season/2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Max Verstappen"));
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers without year param defaults to 2025")
    void getAllDrivers_noYearParam_defaultsTo2025() throws Exception {
        mockMvc.perform(get("/f1/drivers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Max Verstappen"));
    }

    // ── Test 5 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers is public — no Authorization header required")
    void getAllDrivers_publicEndpoint_noAuthRequired() throws Exception {
        mockMvc.perform(get("/f1/drivers").param("year", "2025"))
                .andExpect(status().isOk());
    }

    // ── Test 6 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers/{id} returns 200 with driver DTO for existing id")
    void getDriver_existingId_returns200() throws Exception {
        mockMvc.perform(get("/f1/drivers/{id}", driver.getDriverId()).param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Max Verstappen"));
    }

    // ── Test 7 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers/999999 returns 404 when driver does not exist")
    void getDriver_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/f1/drivers/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    // ── Test 8 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers/{id}?year=2025 DTO contains team name and car number from DriverTeamSeason")
    void getDriver_withSeasonContext_dtoHasTeamAndCarNumber() throws Exception {
        mockMvc.perform(get("/f1/drivers/{id}", driver.getDriverId()).param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamName").value("Red Bull Racing"))
                .andExpect(jsonPath("$.driverNumber").value(1));
    }

    // ── Test 9 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers/{id}?year=1900 DTO teamName is null when no DTS entry for that year")
    void getDriver_noSeasonEntry_dtoTeamNameIsNull() throws Exception {
        mockMvc.perform(get("/f1/drivers/{id}", driver.getDriverId()).param("year", "1900"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamName").doesNotExist());
    }

    // ── Test 10 ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/drivers/{id} DTO teamColour is normalised with leading '#'")
    void getDriver_teamColourGetsHashPrefix() throws Exception {
        mockMvc.perform(get("/f1/drivers/{id}", driver.getDriverId()).param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamColour").value(startsWith("#")));
    }
}
