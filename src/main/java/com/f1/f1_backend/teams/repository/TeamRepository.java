package com.f1.f1_backend.teams.repository;

import com.f1.f1_backend.teams.models.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {

    /** Teams that have drivers entered for the given season */
    @Query("SELECT DISTINCT t FROM Team t " +
           "JOIN t.driverSeasons ds " +
           "WHERE ds.seasonYear = :year " +
           "ORDER BY t.name ASC")
    List<Team> findBySeasonYear(@Param("year") Integer year);
}
