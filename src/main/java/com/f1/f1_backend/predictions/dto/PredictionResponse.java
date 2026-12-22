package com.f1.f1_backend.predictions.dto;

import com.f1.f1_backend.predictions.model.Prediction;

import java.time.LocalDateTime;

/**
 * Response DTO for a saved prediction — returned by all /f1/predictions endpoints.
 */
public record PredictionResponse(
        Long predictionId,
        Long userId,
        Long raceId,
        String predictionType,
        Long predictedDriverId,
        Integer predictedPitstopLap,
        LocalDateTime createdAt
) {
    public static PredictionResponse from(Prediction p) {
        return new PredictionResponse(
                p.getPredictionId(),
                p.getUserId(),
                p.getRaceId(),
                p.getPredictionType().name(),
                p.getPredictedDriverId(),
                p.getPredictedPitstopLap(),
                p.getCreatedAt()
        );
    }
}
