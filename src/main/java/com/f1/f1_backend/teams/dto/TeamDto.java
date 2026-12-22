package com.f1.f1_backend.teams.dto;

import com.f1.f1_backend.teams.models.Team;

public record TeamDto(
        Long   id,
        String fullName,
        String shortName,
        String teamColour,
        String nationality,
        String logoUrl
) {
    public static TeamDto from(Team t) {
        return new TeamDto(
                t.getTeamId(),
                t.getName(),
                t.getShortName(),
                ensureHash(t.getTeamColour()),
                t.getBaseCountry(),
                t.getLogoUrl()
        );
    }

    /** Ensures the colour string always starts with '#'. Returns null if blank. */
    private static String ensureHash(String colour) {
        if (colour == null || colour.isBlank()) return null;
        return colour.startsWith("#") ? colour : "#" + colour;
    }
}
