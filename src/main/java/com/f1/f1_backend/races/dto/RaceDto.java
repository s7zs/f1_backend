package com.f1.f1_backend.races.dto;

import com.f1.f1_backend.races.models.Race;

import java.time.LocalDate;

public record RaceDto(
        Long raceId,
        String raceName,
        Integer seasonYear,
        Integer roundNumber,
        String trackName,
        String trackCountry,
        String trackCity,
        String trackImageUrl,
        LocalDate raceDate,
        String weatherCondition,
        Integer totalLaps,
        Double raceDistanceKm,
        String winnerName,
        String poleName,
        String fastestLapName
) {
    public static RaceDto from(Race r) {
        return new RaceDto(
                r.getRaceId(),
                r.getRaceName(),
                r.getSeasonYear(),
                r.getRoundNumber(),
                r.getTrack() != null ? r.getTrack().getName() : null,
                r.getTrack() != null ? r.getTrack().getCountry() : null,
                r.getTrack() != null ? r.getTrack().getCity() : null,
                r.getTrack() != null ? r.getTrack().getImageUrl() : null,
                r.getRaceDate(),
                r.getWeatherCondition(),
                r.getTotalLaps(),
                r.getRaceDistanceKm(),
                r.getWinnerDriver() != null
                        ? r.getWinnerDriver().getFirstName() + " " + r.getWinnerDriver().getLastName()
                        : null,
                r.getPoleDriver() != null
                        ? r.getPoleDriver().getFirstName() + " " + r.getPoleDriver().getLastName()
                        : null,
                r.getFastestLapDriver() != null
                        ? r.getFastestLapDriver().getFirstName() + " " + r.getFastestLapDriver().getLastName()
                        : null
        );
    }
}
