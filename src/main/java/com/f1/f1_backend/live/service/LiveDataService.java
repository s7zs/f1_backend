package com.f1.f1_backend.live.service;

import com.f1.f1_backend.live.client.OpenF1Client;
import com.f1.f1_backend.live.dto.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Thin caching layer between the controller and OpenF1Client.
 *
 * Rules:
 *  - Every method is @Cacheable with the cache name matching CacheConfig.
 *  - The Mono is blocked here — callers receive plain List<T>.
 *  - Cache key = method arguments (params.toString()).
 */
@Service
public class LiveDataService {

    private final OpenF1Client client;

    public LiveDataService(OpenF1Client client) {
        this.client = client;
    }

    @Cacheable(cacheNames = "live-sessions", key = "#params.toString()")
    public List<LiveSessionDto> getSessions(Map<String, String> params) {
        return client.getSessions(params).block();
    }

    @Cacheable(cacheNames = "live-meetings", key = "#params.toString()")
    public List<LiveMeetingDto> getMeetings(Map<String, String> params) {
        return client.getMeetings(params).block();
    }

    @Cacheable(cacheNames = "live-drivers", key = "#params.toString()")
    public List<LiveDriverDto> getDrivers(Map<String, String> params) {
        return client.getDrivers(params).block();
    }

    @Cacheable(cacheNames = "live-laps", key = "#params.toString()")
    public List<LiveLapDto> getLaps(Map<String, String> params) {
        return client.getLaps(params).block();
    }

    @Cacheable(cacheNames = "live-intervals", key = "#params.toString()")
    public List<LiveIntervalDto> getIntervals(Map<String, String> params) {
        return client.getIntervals(params).block();
    }

    @Cacheable(cacheNames = "live-positions", key = "#params.toString()")
    public List<LivePositionDto> getPositions(Map<String, String> params) {
        return client.getPositions(params).block();
    }

    @Cacheable(cacheNames = "live-pits", key = "#params.toString()")
    public List<LivePitDto> getPits(Map<String, String> params) {
        return client.getPits(params).block();
    }

    @Cacheable(cacheNames = "live-stints", key = "#params.toString()")
    public List<LiveStintDto> getStints(Map<String, String> params) {
        return client.getStints(params).block();
    }

    @Cacheable(cacheNames = "live-race-control", key = "#params.toString()")
    public List<LiveRaceControlDto> getRaceControl(Map<String, String> params) {
        return client.getRaceControl(params).block();
    }

    @Cacheable(cacheNames = "live-weather", key = "#params.toString()")
    public List<LiveWeatherDto> getWeather(Map<String, String> params) {
        return client.getWeather(params).block();
    }

    @Cacheable(cacheNames = "live-starting-grid", key = "#params.toString()")
    public List<LiveStartingGridDto> getStartingGrid(Map<String, String> params) {
        return client.getStartingGrid(params).block();
    }

    @Cacheable(cacheNames = "live-session-result", key = "#params.toString()")
    public List<LiveSessionResultDto> getSessionResult(Map<String, String> params) {
        return client.getSessionResult(params).block();
    }

    @Cacheable(cacheNames = "live-champ-drivers", key = "#params.toString()")
    public List<LiveChampDriverDto> getChampDrivers(Map<String, String> params) {
        return client.getChampDrivers(params).block();
    }

    @Cacheable(cacheNames = "live-champ-teams", key = "#params.toString()")
    public List<LiveChampTeamDto> getChampTeams(Map<String, String> params) {
        return client.getChampTeams(params).block();
    }
}
