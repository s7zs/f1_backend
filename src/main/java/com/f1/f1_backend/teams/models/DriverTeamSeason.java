package com.f1.f1_backend.teams.models;

import com.f1.f1_backend.drivers.models.Driver;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "driver_team_season",
        uniqueConstraints = @UniqueConstraint(columnNames = {"driver_id", "team_id", "season_year"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverTeamSeason {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(name = "season_year", nullable = false)
    private Integer seasonYear;

    @Column(name = "car_number")
    private Integer carNumber;
}

