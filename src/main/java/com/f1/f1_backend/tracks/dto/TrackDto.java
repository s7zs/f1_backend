package com.f1.f1_backend.tracks.dto;

import com.f1.f1_backend.tracks.models.Track;

import java.math.BigDecimal;

public record TrackDto(
        Long id,
        String name,
        String country,
        String city,
        BigDecimal lengthKm,
        Integer numberOfTurns,
        String lapRecordTime,
        String lapRecordHolderName,
        Integer drsZones,
        Integer firstGrandPrixYear,
        String imageUrl
) {
    public static TrackDto from(Track t) {
        String holder = null;
        if (t.getLapRecordHolder() != null) {
            holder = t.getLapRecordHolder().getFirstName() + " " + t.getLapRecordHolder().getLastName();
        }
        return new TrackDto(
                t.getTrackId(),
                t.getName(),
                t.getCountry(),
                t.getCity(),
                t.getLengthKm(),
                t.getNumberOfTurns(),
                t.getLapRecordTime(),
                holder,
                t.getDrsZones(),
                t.getFirstGrandPrixYear(),
                t.getImageUrl()
        );
    }
}
