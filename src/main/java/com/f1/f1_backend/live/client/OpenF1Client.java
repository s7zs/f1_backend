package com.f1.f1_backend.live.client;

import com.f1.f1_backend.live.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Reactive HTTP client that proxies api.openf1.org/v1.
 *
 * Rules:
 *  - Never blocks — all methods return Mono<List<T>>.
 *  - 10-second response timeout on every request.
 *  - Any non-2xx or timeout is caught, logged as WARN, and returns an empty list.
 *    Callers are never exposed to exceptions.
 */
@Component
public class OpenF1Client {

    private static final Logger log = LoggerFactory.getLogger(OpenF1Client.class);
    private static final String BASE_URL = "https://api.openf1.org/v1";

    private final WebClient webClient;

    public OpenF1Client() {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(10));

        this.webClient = WebClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader("Accept", "application/json")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    // ── generic helper ────────────────────────────────────────────────────────

    /**
     * Fires a GET request to {@code path} with the given query params,
     * deserialises the JSON array into {@code List<T>}, and handles all errors.
     */
    private <T> Mono<List<T>> get(String path, Map<String, String> params, Class<T> type) {
        return webClient.get()
                .uri(builder -> {
                    builder.path(path);
                    params.forEach(builder::queryParam);
                    return builder.build();
                })
                .retrieve()
                .onStatus(
                        status -> !status.is2xxSuccessful(),
                        response -> {
                            log.warn("OpenF1 non-2xx {} for path={} params={}", response.statusCode(), path, params);
                            return Mono.error(new RuntimeException("OpenF1 HTTP " + response.statusCode()));
                        }
                )
                .bodyToFlux(type)
                .collectList()
                .timeout(Duration.ofSeconds(10))
                .onErrorResume(ex -> {
                    log.warn("OpenF1 call failed — path={} params={} error={}", path, params, ex.getMessage());
                    return Mono.just(List.of());
                });
    }

    // ── public API — one method per OpenF1 endpoint ───────────────────────────

    public Mono<List<LiveSessionDto>> getSessions(Map<String, String> params) {
        return get("/sessions", params, LiveSessionDto.class);
    }

    public Mono<List<LiveMeetingDto>> getMeetings(Map<String, String> params) {
        return get("/meetings", params, LiveMeetingDto.class);
    }

    public Mono<List<LiveDriverDto>> getDrivers(Map<String, String> params) {
        return get("/drivers", params, LiveDriverDto.class);
    }

    public Mono<List<LiveLapDto>> getLaps(Map<String, String> params) {
        return get("/laps", params, LiveLapDto.class);
    }

    public Mono<List<LiveIntervalDto>> getIntervals(Map<String, String> params) {
        return get("/intervals", params, LiveIntervalDto.class);
    }

    public Mono<List<LivePositionDto>> getPositions(Map<String, String> params) {
        return get("/position", params, LivePositionDto.class);
    }

    public Mono<List<LivePitDto>> getPits(Map<String, String> params) {
        return get("/pit", params, LivePitDto.class);
    }

    public Mono<List<LiveStintDto>> getStints(Map<String, String> params) {
        return get("/stints", params, LiveStintDto.class);
    }

    public Mono<List<LiveRaceControlDto>> getRaceControl(Map<String, String> params) {
        return get("/race_control", params, LiveRaceControlDto.class);
    }

    public Mono<List<LiveWeatherDto>> getWeather(Map<String, String> params) {
        return get("/weather", params, LiveWeatherDto.class);
    }

    public Mono<List<LiveStartingGridDto>> getStartingGrid(Map<String, String> params) {
        return get("/starting_grid", params, LiveStartingGridDto.class);
    }

    public Mono<List<LiveSessionResultDto>> getSessionResult(Map<String, String> params) {
        return get("/session_result", params, LiveSessionResultDto.class);
    }

    public Mono<List<LiveChampDriverDto>> getChampDrivers(Map<String, String> params) {
        return get("/championship_drivers", params, LiveChampDriverDto.class);
    }

    public Mono<List<LiveChampTeamDto>> getChampTeams(Map<String, String> params) {
        return get("/championship_teams", params, LiveChampTeamDto.class);
    }
}
