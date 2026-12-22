package com.f1.f1_backend.races.models;

import com.f1.f1_backend.drivers.models.Driver;
import com.f1.f1_backend.tracks.models.Track;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "races",
        uniqueConstraints = @UniqueConstraint(columnNames = {"season_year", "round_number"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Race {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "race_id")
    private Long raceId;

    @Column(name = "race_name", nullable = false, length = 100)
    private String raceName;

    @Column(name = "season_year", nullable = false)
    private Integer seasonYear;

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber;

   @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    @Column(name = "race_date")
    private LocalDate raceDate;

    @Column(name = "weather_condition", length = 50)
    private String weatherCondition;

    @Column(name = "total_laps")
    private Integer totalLaps;

    @Column(name = "race_distance_km")
    private Double raceDistanceKm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pole_driver_id")
    private Driver poleDriver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winner_driver_id")
    private Driver winnerDriver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fastest_lap_driver_id")
    private Driver fastestLapDriver;

    @OneToMany(mappedBy = "race", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RaceResult> results = new ArrayList<>();
}

