package com.f1.f1_backend.predictions.repository;

import com.f1.f1_backend.predictions.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    /** All predictions made by a specific user for a specific race. */
    List<Prediction> findByUserIdAndRaceId(Long userId, Long raceId);

    /** All predictions for a race (any user) — used for leaderboard views. */
    List<Prediction> findByRaceId(Long raceId);

    /** Check whether a user already submitted a given type of prediction for a race. */
    Optional<Prediction> findByUserIdAndRaceIdAndPredictionType(
            Long userId,
            Long raceId,
            Prediction.PredictionType predictionType
    );
}
