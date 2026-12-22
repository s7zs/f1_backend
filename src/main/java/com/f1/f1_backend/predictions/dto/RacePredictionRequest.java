package com.f1.f1_backend.predictions.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request body for POST /f1/predictions/race.
 * The caller predicts which driver will win the specified race.
 */
public record RacePredictionRequest(
        @NotNull(message = "raceId is required")
        Long raceId,

        @NotNull(message = "predictedDriverId is required")
        Long predictedDriverId
) {}
