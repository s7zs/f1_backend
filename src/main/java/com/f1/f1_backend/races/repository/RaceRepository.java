package com.f1.f1_backend.races.repository;

import com.f1.f1_backend.races.models.Race;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RaceRepository extends JpaRepository<Race, Long> {

    List<Race> findBySeasonYearOrderByRoundNumberAsc(Integer seasonYear);

    @Query("SELECT r FROM Race r JOIN FETCH r.track WHERE r.raceId = :id")
    Optional<Race> findByIdWithTrack(@Param("id") Long id);

    @Query("SELECT r FROM Race r JOIN FETCH r.track WHERE r.seasonYear = :year ORDER BY r.roundNumber ASC")
    List<Race> findBySeasonYearWithTrack(@Param("year") Integer year);
}
