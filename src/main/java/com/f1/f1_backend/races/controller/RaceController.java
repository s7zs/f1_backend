package com.f1.f1_backend.races.controller;

import com.f1.f1_backend.races.dto.RaceDto;
import com.f1.f1_backend.races.dto.RaceResultDto;
import com.f1.f1_backend.races.repository.RaceRepository;
import com.f1.f1_backend.races.repository.RaceResultRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/f1/races")
@RequiredArgsConstructor
public class RaceController {

    private final RaceRepository raceRepo;
    private final RaceResultRepository resultRepo;

    /** GET /f1/races?year=2025 — all races for a season */
    @GetMapping
    public List<RaceDto> getRaces(@RequestParam(defaultValue = "2025") Integer year) {
        return raceRepo.findBySeasonYearWithTrack(year)
                .stream()
                .map(RaceDto::from)
                .toList();
    }

    /** GET /f1/races/{id} — single race details */
    @GetMapping("/{id}")
    public ResponseEntity<RaceDto> getRace(@PathVariable Long id) {
        return raceRepo.findByIdWithTrack(id)
                .map(RaceDto::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** GET /f1/races/{id}/results — race results sorted by finish position */
    @GetMapping("/{id}/results")
    public List<RaceResultDto> getResults(@PathVariable Long id) {
        return resultRepo.findByRaceIdWithDetails(id)
                .stream()
                .map(RaceResultDto::from)
                .toList();
    }
}
