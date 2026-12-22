package com.f1.f1_backend.drivers.repository;

import com.f1.f1_backend.drivers.models.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {

    /** All drivers who have a DriverTeamSeason entry for the given year */
    @Query("SELECT DISTINCT d FROM Driver d " +
           "JOIN d.teamSeasons ts " +
           "WHERE ts.seasonYear = :year " +
           "ORDER BY d.lastName ASC")
    List<Driver> findBySeasonYear(@Param("year") Integer year);
}
