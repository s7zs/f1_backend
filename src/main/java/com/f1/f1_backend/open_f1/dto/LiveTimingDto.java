package com.f1.f1_backend.open_f1.dto;

import java.util.List;

/**
 * Aggregated live-timing response returned by /f1/live/timing.
 * Built by OpenF1Service from several OpenF1 endpoints.
 */
public record LiveTimingDto(
        SessionInfo     session,
        List<DriverTiming> timing,
        List<RaceMessage>  raceControl,
        WeatherInfo     weather
) {

    public record SessionInfo(
            Integer sessionKey,
            String  sessionName,
            String  sessionType,
            String  circuitShortName,
            String  countryName,
            String  location,
            String  year,
            String  status          // "Upcoming" | "Live" | "Finished"
    ) {}

    public record DriverTiming(
            Integer position,
            Integer driverNumber,
            String  nameAcronym,    // "VER"
            String  fullName,       // "Max VERSTAPPEN"
            String  teamName,
            String  teamColour,     // "#3671C6"
            String  headshotUrl,
            String  interval,       // "+0.234" or "LEADER"
            String  gapToLeader,    // "+1.234" or "LEADER"
            String  lastLapTime,    // formatted "1:13.456" or null
            Integer lapNumber,
            Boolean isPitOutLap
    ) {}

    public record RaceMessage(
            String category,
            String message,
            String flag,            // "GREEN" | "YELLOW" | "RED" | "SC" | "VSC" | null
            Integer lapNumber,
            String date
    ) {}

    public record WeatherInfo(
            Double  airTemperature,
            Double  trackTemperature,
            Double  humidity,
            Double  windSpeed,
            Integer rainfall        // 0 = dry, 1 = wet
    ) {}
}
