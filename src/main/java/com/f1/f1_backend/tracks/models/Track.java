package com.f1.f1_backend.tracks.models;


import com.f1.f1_backend.drivers.models.Driver;
import com.f1.f1_backend.races.models.Race;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tracks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Track {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "track_id")
    private Long trackId;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "country", nullable = false, length = 60)
    private String country;

    @Column(name = "city", length = 60)
    private String city;

    @Column(name = "length_km", precision = 5, scale = 3)
    private BigDecimal lengthKm;

    @Column(name = "number_of_turns")
    private Integer numberOfTurns;

    @Column(name = "lap_record_time", length = 20)
    private String lapRecordTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lap_record_holder_id")
    private Driver lapRecordHolder;

    @Column(name = "drs_zones")
    private Integer drsZones;

    @Column(name = "first_grand_prix_year")
    private Integer firstGrandPrixYear;

   //@Enumerated(EnumType.STRING)
   //@Column(name = "circuit_type", length = 20)
   //private CircuitType circuitType;

    @Column(name = "image_url")
    private String imageUrl;

    @OneToMany(mappedBy = "track", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Race> races = new ArrayList<>();


}
