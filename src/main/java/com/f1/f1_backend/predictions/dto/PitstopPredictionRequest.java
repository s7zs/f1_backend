package com.f1.f1_backend.predictions.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for POST /f1/predictions/pitstop.
 * The caller predicts on which lap the specified driver will make their first pitstop.
 */
public record PitstopPredictionRequest(
        @NotNull(message = "raceId is required")
        Long raceId,

        @NotNull(message = "driverId is required")
        Long driverId,

        @NotNull(message = "predictedLap is required")
        @Min(value = 1, message = "Predicted lap must be at least 1")
        Integer predictedLap
) {}
