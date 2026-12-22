package com.f1.f1_backend.races.controller;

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
 * Integration tests for {@link RaceController}.
 *
 * Test plan (10 tests):
 *   1.  GET /f1/races?year=2025              — returns list of races for the year
 *   2.  GET /f1/races?year=1900              — empty list for year with no races
 *   3.  GET /f1/races                        — defaults to year 2025
 *   4.  GET /f1/races                        — public endpoint, no auth needed
 *   5.  GET /f1/races/{id}                   — returns 200 with DTO for existing race
 *   6.  GET /f1/races/999                    — returns 404 for unknown id
 *   7.  GET /f1/races/{id}                   — DTO contains flattened track fields
 *   8.  GET /f1/races/{id}/results           — returns 200 with results list
 *   9.  GET /f1/races/{id}/results           — empty list when race has no results
 *  10.  GET /f1/races/{id}/results           — results ordered by finish position asc
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RaceControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired RaceRepository raceRepo;
    @Autowired RaceResultRepository resultRepo;
    @Autowired TrackRepository trackRepo;
    @Autowired DriverRepository driverRepo;
    @Autowired TeamRepository teamRepo;

    @MockitoBean LiveDataService liveDataService;

    private Track track;
    private Race race;

    @BeforeEach
    void setUp() {
        track = trackRepo.save(Track.builder()
                .name("Circuit de Monaco")
                .country("Monaco")
                .city("Monte Carlo")
                .imageUrl("https://img.example.com/monaco.jpg")
                .build());

        race = raceRepo.save(Race.builder()
                .raceName("Monaco Grand Prix")
                .seasonYear(2025)
                .roundNumber(8)
                .track(track)
                .raceDate(LocalDate.of(2025, 5, 25))
                .weatherCondition("Sunny")
                .totalLaps(78)
                .raceDistanceKm(260.286)
                .build());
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
    @DisplayName("GET /f1/races?year=2025 returns list of races for that season")
    void getRaces_validYear_returnsRaceList() throws Exception {
        mockMvc.perform(get("/f1/races").param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].raceName").value("Monaco Grand Prix"));
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races?year=1900 returns empty list for year with no races")
    void getRaces_yearWithNoRaces_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/f1/races").param("year", "1900"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races without year param defaults to 2025")
    void getRaces_noYearParam_defaultsTo2025() throws Exception {
        // setUp already created a 2025 race — must appear in default response
        mockMvc.perform(get("/f1/races"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].seasonYear").value(2025));
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races is public — no Authorization header required")
    void getRaces_publicEndpoint_noAuthRequired() throws Exception {
        // No token — should still return 200
        mockMvc.perform(get("/f1/races").param("year", "2025"))
                .andExpect(status().isOk());
    }

    // ── Test 5 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races/{id} returns 200 with race DTO for existing id")
    void getRace_existingId_returns200() throws Exception {
        mockMvc.perform(get("/f1/races/{id}", race.getRaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.raceId").value(race.getRaceId()))
                .andExpect(jsonPath("$.raceName").value("Monaco Grand Prix"));
    }

    // ── Test 6 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races/999999 returns 404 when id does not exist")
    void getRace_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/f1/races/{id}", 999_999L))
                .andExpect(status().isNotFound());
    }

    // ── Test 7 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races/{id} DTO contains flattened track fields")
    void getRace_dtoContainsTrackFields() throws Exception {
        mockMvc.perform(get("/f1/races/{id}", race.getRaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackName").value("Circuit de Monaco"))
                .andExpect(jsonPath("$.trackCountry").value("Monaco"))
                .andExpect(jsonPath("$.trackCity").value("Monte Carlo"));
    }

    // ── Test 8 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races/{id}/results returns 200 with results list")
    void getResults_raceWithResults_returns200() throws Exception {
        Driver driver = driverRepo.save(Driver.builder()
                .firstName("Max").lastName("Verstappen")
                .nationality("Dutch").build());
        Team team = teamRepo.save(Team.builder().name("Red Bull Racing").build());

        resultRepo.save(RaceResult.builder()
                .race(race).driver(driver).team(team)
                .finishPosition(1).gridPosition(1)
                .pointsAwarded(25.0).lapsCompleted(78)
                .status(RaceResult.RaceStatus.FINISHED)
                .build());

        mockMvc.perform(get("/f1/races/{id}/results", race.getRaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].driverName").value("Max Verstappen"))
                .andExpect(jsonPath("$[0].finishPosition").value(1));
    }

    // ── Test 9 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races/{id}/results returns empty list when race has no results")
    void getResults_raceWithNoResults_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/f1/races/{id}/results", race.getRaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ── Test 10 ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /f1/races/{id}/results are ordered by finish position ascending")
    void getResults_orderedByFinishPositionAsc() throws Exception {
        Driver d1 = driverRepo.save(Driver.builder().firstName("Lewis").lastName("Hamilton").nationality("British").build());
        Driver d2 = driverRepo.save(Driver.builder().firstName("George").lastName("Russell").nationality("British").build());
        Team team = teamRepo.save(Team.builder().name("Mercedes").build());

        resultRepo.save(RaceResult.builder()
                .race(race).driver(d2).team(team)
                .finishPosition(2).gridPosition(3)
                .pointsAwarded(18.0).lapsCompleted(78)
                .status(RaceResult.RaceStatus.FINISHED).build());

        resultRepo.save(RaceResult.builder()
                .race(race).driver(d1).team(team)
                .finishPosition(1).gridPosition(2)
                .pointsAwarded(25.0).lapsCompleted(78)
                .status(RaceResult.RaceStatus.FINISHED).build());

        mockMvc.perform(get("/f1/races/{id}/results", race.getRaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].finishPosition").value(1))
                .andExpect(jsonPath("$[1].finishPosition").value(2));
    }
}
