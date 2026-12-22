package com.f1.f1_backend.live.controller;

import com.f1.f1_backend.live.dto.*;
import com.f1.f1_backend.live.service.LiveDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Exposes OpenF1 data under /f1/live/*.
 *
 * Rules:
 *  - All routes are GET and return 200 with the list (empty list if nothing found).
 *  - If session_key is absent, it defaults to "latest".
 *  - If meeting_key is absent, it defaults to "latest".
 *  - Params are forwarded as-is to the service (and then to OpenF1).
 */
@RestController
@RequestMapping("/f1/live")
public class LiveDataController {

    private final LiveDataService service;

    public LiveDataController(LiveDataService service) {
        this.service = service;
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /** Copies params and injects smart defaults so OpenF1 always gets a key. */
    private Map<String, String> withDefaults(Map<String, String> raw) {
        Map<String, String> params = new HashMap<>(raw);
        params.putIfAbsent("session_key", "latest");
        params.putIfAbsent("meeting_key", "latest");
        return params;
    }

    /** Same as withDefaults but does NOT inject session_key (sessions/meetings endpoints). */
    private Map<String, String> meetingDefaults(Map<String, String> raw) {
        Map<String, String> params = new HashMap<>(raw);
        params.putIfAbsent("meeting_key", "latest");
        return params;
    }

    // ── endpoints ─────────────────────────────────────────────────────────────

    @GetMapping("/sessions")
    public ResponseEntity<List<LiveSessionDto>> getSessions(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getSessions(meetingDefaults(params)));
    }

    @GetMapping("/meetings")
    public ResponseEntity<List<LiveMeetingDto>> getMeetings(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getMeetings(meetingDefaults(params)));
    }

    @GetMapping("/drivers")
    public ResponseEntity<List<LiveDriverDto>> getDrivers(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getDrivers(withDefaults(params)));
    }

    @GetMapping("/laps")
    public ResponseEntity<List<LiveLapDto>> getLaps(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getLaps(withDefaults(params)));
    }

    @GetMapping("/intervals")
    public ResponseEntity<List<LiveIntervalDto>> getIntervals(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getIntervals(withDefaults(params)));
    }

    @GetMapping("/positions")
    public ResponseEntity<List<LivePositionDto>> getPositions(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getPositions(withDefaults(params)));
    }

    @GetMapping("/pits")
    public ResponseEntity<List<LivePitDto>> getPits(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getPits(withDefaults(params)));
    }

    @GetMapping("/stints")
    public ResponseEntity<List<LiveStintDto>> getStints(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getStints(withDefaults(params)));
    }

    @GetMapping("/race-control")
    public ResponseEntity<List<LiveRaceControlDto>> getRaceControl(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getRaceControl(withDefaults(params)));
    }

    @GetMapping("/weather")
    public ResponseEntity<List<LiveWeatherDto>> getWeather(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getWeather(withDefaults(params)));
    }

    @GetMapping("/starting-grid")
    public ResponseEntity<List<LiveStartingGridDto>> getStartingGrid(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getStartingGrid(withDefaults(params)));
    }

    @GetMapping("/session-result")
    public ResponseEntity<List<LiveSessionResultDto>> getSessionResult(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getSessionResult(withDefaults(params)));
    }

    @GetMapping("/champ-drivers")
    public ResponseEntity<List<LiveChampDriverDto>> getChampDrivers(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getChampDrivers(meetingDefaults(params)));
    }

    @GetMapping("/champ-teams")
    public ResponseEntity<List<LiveChampTeamDto>> getChampTeams(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(service.getChampTeams(meetingDefaults(params)));
    }
}
