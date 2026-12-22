package com.f1.f1_backend.tracks.repository;

import com.f1.f1_backend.tracks.models.Track;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrackRepository extends JpaRepository<Track, Long> {

    @Query("SELECT t FROM Track t LEFT JOIN FETCH t.lapRecordHolder ORDER BY t.name")
    List<Track> findAllWithHolder();

    @Query("SELECT t FROM Track t LEFT JOIN FETCH t.lapRecordHolder WHERE t.trackId = :id")
    Optional<Track> findByIdWithHolder(@Param("id") Long id);
}
