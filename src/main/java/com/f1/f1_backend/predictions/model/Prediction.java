package com.f1.f1_backend.predictions.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Stores a single user prediction for either a race winner or a pitstop lap.
 * One user can hold multiple predictions per race (one RACE-type, one PITSTOP-type).
 */
@Entity
@Table(
        name = "predictions",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"user_id", "race_id", "prediction_type"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prediction_id")
    private Long predictionId;

    /** FK to users.user_id — stored as plain Long to avoid deep graph loading. */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** FK to races.race_id — stored as plain Long. */
    @Column(name = "race_id", nullable = false)
    private Long raceId;

    @Enumerated(EnumType.STRING)
    @Column(name = "prediction_type", nullable = false, length = 20)
    private PredictionType predictionType;

    /** Driver the user predicts will win (RACE) or pit at the given lap (PITSTOP). */
    @Column(name = "predicted_driver_id")
    private Long predictedDriverId;

    /** Lap number for a PITSTOP prediction. Null for RACE-type predictions. */
    @Column(name = "predicted_pitstop_lap")
    private Integer predictedPitstopLap;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum PredictionType {
        RACE, PITSTOP
    }
}
