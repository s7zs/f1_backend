package com.f1.f1_backend.teams.controller;

import com.f1.f1_backend.teams.dto.TeamDto;
import com.f1.f1_backend.teams.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/f1/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamRepository teamRepo;

    /** GET /f1/teams?year=2025 — all teams for a season */
    @GetMapping
    public List<TeamDto> getTeams(@RequestParam(defaultValue = "2025") Integer year) {
        return teamRepo.findBySeasonYear(year)
                .stream()
                .map(TeamDto::from)
                .toList();
    }

    /** GET /f1/teams/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<TeamDto> getTeam(@PathVariable Long id) {
        return teamRepo.findById(id)
                .map(TeamDto::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
