package com.f1.f1_backend.races.dto;

import com.f1.f1_backend.races.models.RaceResult;

public record RaceResultDto(
        Long resultId,
        Long driverId,
        String driverName,
        String nationality,
        String profileImageUrl,
        Long teamId,
        String teamName,
        Integer gridPosition,
        Integer finishPosition,
        Double pointsAwarded,
        Integer lapsCompleted,
        String raceTime,
        String status
) {
    public static RaceResultDto from(RaceResult rr) {
        return new RaceResultDto(
                rr.getResultId(),
                rr.getDriver().getDriverId(),
                rr.getDriver().getFirstName() + " " + rr.getDriver().getLastName(),
                rr.getDriver().getNationality(),
                rr.getDriver().getProfileImageUrl(),
                rr.getTeam().getTeamId(),
                rr.getTeam().getName(),
                rr.getGridPosition(),
                rr.getFinishPosition(),
                rr.getPointsAwarded(),
                rr.getLapsCompleted(),
                rr.getRaceTime(),
                rr.getStatus() != null ? rr.getStatus().name() : null
        );
    }
}
