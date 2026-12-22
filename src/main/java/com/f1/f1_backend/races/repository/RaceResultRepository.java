package com.f1.f1_backend.races.repository;

import com.f1.f1_backend.races.models.RaceResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RaceResultRepository extends JpaRepository<RaceResult, Long> {

    @Query("SELECT rr FROM RaceResult rr " +
           "JOIN FETCH rr.driver d " +
           "JOIN FETCH rr.team t " +
           "WHERE rr.race.raceId = :raceId " +
           "ORDER BY rr.finishPosition ASC NULLS LAST")
    List<RaceResult> findByRaceIdWithDetails(@Param("raceId") Long raceId);

    // Driver standings: sum points per driver for a season
    @Query("SELECT rr.driver.driverId, rr.driver.firstName, rr.driver.lastName, " +
           "SUM(rr.pointsAwarded) " +
           "FROM RaceResult rr JOIN rr.race r " +
           "WHERE r.seasonYear = :year " +
           "GROUP BY rr.driver.driverId, rr.driver.firstName, rr.driver.lastName " +
           "ORDER BY SUM(rr.pointsAwarded) DESC")
    List<Object[]> findDriverStandingsByYear(@Param("year") Integer year);

    // Constructor standings: sum points per team for a season
    @Query("SELECT rr.team.teamId, rr.team.name, SUM(rr.pointsAwarded) " +
           "FROM RaceResult rr JOIN rr.race r " +
           "WHERE r.seasonYear = :year " +
           "GROUP BY rr.team.teamId, rr.team.name " +
           "ORDER BY SUM(rr.pointsAwarded) DESC")
    List<Object[]> findConstructorStandingsByYear(@Param("year") Integer year);
}
