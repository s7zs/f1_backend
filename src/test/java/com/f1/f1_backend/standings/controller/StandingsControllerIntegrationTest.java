package com.f1.f1_backend.standings.controller;

import com.f1.f1_backend.drivers.models.Driver;
import com.f1.f1_backend.drivers.repository.DriverRepository;
import com.f1.f1_backend.live.service.LiveDataService;
import com.f1.f1_backend.races.models.Race;
import com.f1.f1_backend.races.models.RaceResult;
import com.f1.f1_backend.races.repository.RaceRepository;
import com.f1.f1_backend.races.repository.RaceResultRepository;
import com.f1.f1_backend.teams.models.Team;
import com.f1.f1_backend.teams.repository.TeamRepository;
import com.f1.f1_backend.tracks.models.Track;
import com.f1.f1_backend.tracks.repository.TrackRepository;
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

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for {@link StandingsController}.
 *
 * Standings are computed on the fly from race_results — no standings table exists.
 *
 * Test plan (4 tests):
 *   1. GET /f1/standings/drivers?year=2025       — returns ranked driver standings
 *   2. GET /f1/standings/constructors?year=2025  — returns ranked constructor standings
 *   3. GET /f1/standings/drivers?year=1900       — empty list when no results for year
 *   4. GET /f1/standings/drivers                 — public endpoint, no auth required
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StandingsControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired RaceResultRepository resultRepo;
    @Autowired RaceRepository raceRepo;
    @Autowired TrackRepository trackRepo;
    @Autowired DriverRepository driverRepo;
    @Autowired TeamRepository teamRepo;

    @MockitoBean LiveDataService liveDataService;

    @BeforeEach
    void setUp() {
        Track track = trackRepo.save(Track.builder()
                .name("Silverstone").country("UK").city("Silverstone").build());

        Race race = raceRepo.save(Race.builder()
                .raceName("British Grand Prix").seasonYear(2025)
                .roundNumber(10).track(track)
                .raceDate(LocalDate.of(2025, 7, 6)).build());

        Driver max = driverRepo.save(Driver.builder()
                .firstName("Max").lastName("Verstappen").nationality("Dutch").build());
        Driver lewis = driverRepo.save(Driver.builder()
                .firstName("Lewis").lastName("Hamilton").nationality("British").build());

        Team redBull  = teamRepo.save(Team.builder().name("Red Bull Racing").build());
        Team mercedes = teamRepo.save(Team.builder().name("Mercedes").build());

        resultRepo.save(RaceResult.builder()
                .race(race).driver(max).team(redBull)
                .finishPosition(1).gridPosition(1).pointsAwarded(25.0)
                .lapsCompleted(52).status(RaceResult.RaceStatus.FINISHED).build());

        resultRepo.save(RaceResult.builder()
                .race(race).driver(lewis).team(mercedes)
                .finishPosition(2).gridPosition(3).pointsAwarded(18.0)
                .lapsCompleted(52).status(RaceResult.RaceStatus.FINISHED).build());
    }

    @AfterEach
    void cleanUp() {
        resultRepo.deleteAll();
        raceRepo.deleteAll();
        trackRepo.deleteAll();
        driverRepo.deleteAll();
        teamRepo.deleteAll();
    }

    // ── Test 1 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/standings/drivers?year=2025 returns ranked driver standings")
    void driverStandings_returns200WithRankedList() throws Exception {
        mockMvc.perform(get("/f1/standings/drivers").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                // Position 1 has most points (25 > 18)
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[0].name").value(containsString("Verstappen")))
                .andExpect(jsonPath("$[0].points").value(25.0))
                // Position 2
                .andExpect(jsonPath("$[1].position").value(2))
                .andExpect(jsonPath("$[1].points").value(18.0));
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/standings/constructors?year=2025 returns ranked constructor standings")
    void constructorStandings_returns200WithRankedList() throws Exception {
        mockMvc.perform(get("/f1/standings/constructors").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[0].name").value("Red Bull Racing"))
                .andExpect(jsonPath("$[0].points").value(25.0))
                .andExpect(jsonPath("$[1].name").value("Mercedes"))
                .andExpect(jsonPath("$[1].points").value(18.0));
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/standings/drivers?year=1900 returns empty list when no results for that year")
    void driverStandings_yearWithNoResults_returnsEmpty() throws Exception {
        mockMvc.perform(get("/f1/standings/drivers").param("year", "1900"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/standings/drivers is public — no Authorization header required")
    void standings_publicEndpoint_noAuthRequired() throws Exception {
        mockMvc.perform(get("/f1/standings/drivers").param("year", "2025"))
                .andExpect(status().isOk());
    }
}
