package com.f1.f1_backend.standings.controller;

import com.f1.f1_backend.races.repository.RaceResultRepository;
import com.f1.f1_backend.standings.dto.StandingDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/f1/standings")
@RequiredArgsConstructor
public class StandingsController {

    private final RaceResultRepository resultRepo;

    /**
     * GET /f1/standings/drivers?year=2025
     * Returns driver championship standings for the season, sorted by points descending.
     */
    @GetMapping("/drivers")
    public List<StandingDto> driverStandings(@RequestParam(defaultValue = "2025") Integer year) {
        List<Object[]> rows = resultRepo.findDriverStandingsByYear(year);
        List<StandingDto> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            String fullName = row[1] + " " + row[2];
            Double points = row[3] != null ? ((Number) row[3]).doubleValue() : 0.0;
            result.add(new StandingDto(i + 1, ((Number) row[0]).longValue(), fullName, null, points));
        }
        return result;
    }

    /**
     * GET /f1/standings/constructors?year=2025
     * Returns constructor championship standings for the season.
     */
    @GetMapping("/constructors")
    public List<StandingDto> constructorStandings(@RequestParam(defaultValue = "2025") Integer year) {
        List<Object[]> rows = resultRepo.findConstructorStandingsByYear(year);
        List<StandingDto> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            Double points = row[2] != null ? ((Number) row[2]).doubleValue() : 0.0;
            result.add(new StandingDto(i + 1, ((Number) row[0]).longValue(), (String) row[1], null, points));
        }
        return result;
    }
}
