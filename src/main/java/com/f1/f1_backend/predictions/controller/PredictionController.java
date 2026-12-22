package com.f1.f1_backend.predictions.controller;

import com.f1.f1_backend.predictions.dto.PitstopPredictionRequest;
import com.f1.f1_backend.predictions.dto.PredictionResponse;
import com.f1.f1_backend.predictions.dto.RacePredictionRequest;
import com.f1.f1_backend.predictions.model.Prediction;
import com.f1.f1_backend.predictions.repository.PredictionRepository;
import com.f1.f1_backend.users.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Authenticated predictions endpoints.
 * All routes under /f1/predictions require a valid JWT (enforced by SecurityConfig
 * default rule: anything not explicitly permitted requires authentication).
 *
 * POST /f1/predictions/race     — predict the race winner
 * POST /f1/predictions/pitstop  — predict a driver's first pitstop lap
 * GET  /f1/predictions/my       — retrieve the caller's predictions for a race
 */
@RestController
@RequestMapping("/f1/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionRepository predictionRepo;

    // -------------------------------------------------------------------------
    // Submit a race-winner prediction
    // -------------------------------------------------------------------------

    @PostMapping("/race")
    public ResponseEntity<?> submitRacePrediction(
            @Valid @RequestBody RacePredictionRequest request,
            Authentication authentication) {

        Long userId = currentUserId(authentication);

        // Upsert — overwrite an existing prediction for the same race
        Prediction prediction = predictionRepo
                .findByUserIdAndRaceIdAndPredictionType(userId, request.raceId(), Prediction.PredictionType.RACE)
                .orElse(Prediction.builder()
                        .userId(userId)
                        .raceId(request.raceId())
                        .predictionType(Prediction.PredictionType.RACE)
                        .build());

        prediction.setPredictedDriverId(request.predictedDriverId());
        prediction.setPredictedPitstopLap(null);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PredictionResponse.from(predictionRepo.save(prediction)));
    }

    // -------------------------------------------------------------------------
    // Submit a pitstop prediction
    // -------------------------------------------------------------------------

    @PostMapping("/pitstop")
    public ResponseEntity<?> submitPitstopPrediction(
            @Valid @RequestBody PitstopPredictionRequest request,
            Authentication authentication) {

        Long userId = currentUserId(authentication);

        Prediction prediction = predictionRepo
                .findByUserIdAndRaceIdAndPredictionType(userId, request.raceId(), Prediction.PredictionType.PITSTOP)
                .orElse(Prediction.builder()
                        .userId(userId)
                        .raceId(request.raceId())
                        .predictionType(Prediction.PredictionType.PITSTOP)
                        .build());

        prediction.setPredictedDriverId(request.driverId());
        prediction.setPredictedPitstopLap(request.predictedLap());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PredictionResponse.from(predictionRepo.save(prediction)));
    }

    // -------------------------------------------------------------------------
    // Retrieve the caller's predictions for a race
    // -------------------------------------------------------------------------

    @GetMapping("/my")
    public List<PredictionResponse> getMyPredictions(
            @RequestParam Long raceId,
            Authentication authentication) {

        Long userId = currentUserId(authentication);
        return predictionRepo.findByUserIdAndRaceId(userId, raceId)
                .stream()
                .map(PredictionResponse::from)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Local exception handlers
    // -------------------------------------------------------------------------

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleConflict(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Long currentUserId(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return user.getUserId();
    }
}
