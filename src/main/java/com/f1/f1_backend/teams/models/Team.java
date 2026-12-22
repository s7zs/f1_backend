package com.f1.f1_backend.teams.models;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "team_id")
    private Long teamId;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "base_country", length = 60)
    private String baseCountry;

    @Column(name = "team_principal", length = 100)
    private String teamPrincipal;

    @Column(name = "technical_director", length = 100)
    private String technicalDirector;

    @Column(name = "engine_supplier", length = 60)
    private String engineSupplier;

    @Column(name = "year_founded")
    private Integer yearFounded;

    @Column(name = "championships_won")
    private Integer championshipsWon;

    @Column(name = "logo_url")
    private String logoUrl;

    /** Abbreviated name shown in tight UI (e.g. "RBR", "Mercedes"). */
    @Column(name = "short_name", length = 10)
    private String shortName;

    /** Hex team colour WITHOUT the leading # (e.g. "3671C6").
     *  The DTO layer normalises it to "#3671C6" before sending to clients. */
    @Column(name = "team_colour", length = 10)
    private String teamColour;

    @OneToMany(mappedBy = "team", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<DriverTeamSeason> driverSeasons = new ArrayList<>();
}