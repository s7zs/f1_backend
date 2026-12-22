package com.f1.f1_backend.races.models;


import com.f1.f1_backend.drivers.models.Driver;
import com.f1.f1_backend.teams.models.Team;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "race_results",
        uniqueConstraints = @UniqueConstraint(columnNames = {"race_id", "driver_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "result_id")
    private Long resultId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "race_id", nullable = false)
    private Race race;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(name = "grid_position")
    private Integer gridPosition;

    @Column(name = "finish_position")
    private Integer finishPosition;

    @Column(name = "points_awarded")
    private Double pointsAwarded;

    @Column(name = "laps_completed")
    private Integer lapsCompleted;

    @Column(name = "race_time", length = 20)
    private String raceTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RaceStatus status;

    public enum RaceStatus {
        FINISHED, DNF, DSQ, DNS
    }
}
