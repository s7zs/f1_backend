package com.f1.f1_backend.drivers.dto;

import com.f1.f1_backend.drivers.models.Driver;
import com.f1.f1_backend.teams.models.DriverTeamSeason;

public record DriverDto(
        Long   id,
        Integer driverNumber,
        String nameAcronym,
        String fullName,
        String teamName,
        String teamColour,
        String nationality,
        String headshotUrl
) {
    public static DriverDto from(Driver d, Integer season) {
        DriverTeamSeason current = d.getTeamSeasons().stream()
                .filter(ts -> ts.getSeasonYear().equals(season))
                .findFirst()
                .orElse(null);

        return new DriverDto(
                d.getDriverId(),
                current != null ? current.getCarNumber() : null,
                d.getNameAcronym(),
                d.getFirstName() + " " + d.getLastName(),
                current != null ? current.getTeam().getName() : null,
                ensureHash(d.getTeamColour()),
                d.getNationality(),
                d.getProfileImageUrl()
        );
    }

    /** Ensures the colour string always starts with '#'. Returns null if blank. */
    private static String ensureHash(String colour) {
        if (colour == null || colour.isBlank()) return null;
        return colour.startsWith("#") ? colour : "#" + colour;
    }
}
