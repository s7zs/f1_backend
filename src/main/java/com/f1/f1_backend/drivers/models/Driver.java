package com.f1.f1_backend.drivers.models;

import com.f1.f1_backend.teams.models.DriverTeamSeason;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "drivers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "driver_id")
    private Long driverId;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "nationality", length = 60)
    private String nationality;

    @Column(name = "debut_year")
    private Integer debutYear;

    @Column(name = "world_championships")
    private Integer worldChampionships;

    @Column(name = "career_wins")
    private Integer careerWins;

    @Column(name = "career_podiums")
    private Integer careerPodiums;

    @Column(name = "career_poles")
    private Integer careerPoles;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    /** 3-letter acronym shown on timing screens (e.g. "VER", "HAM"). */
    @Column(name = "name_acronym", length = 5)
    private String nameAcronym;

    /** Hex team colour WITHOUT the leading #  (e.g. "3671C6").
     *  The DTO layer normalises it to "#3671C6" before sending to clients. */
    @Column(name = "team_colour", length = 10)
    private String teamColour;

   @OneToMany(mappedBy = "driver", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<DriverTeamSeason> teamSeasons = new ArrayList<>();
}
