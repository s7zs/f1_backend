package com.f1.f1_backend.tracks.controller;

import com.f1.f1_backend.tracks.dto.TrackDto;
import com.f1.f1_backend.tracks.repository.TrackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/f1/tracks")
@RequiredArgsConstructor
public class TrackController {

    private final TrackRepository trackRepo;

    @GetMapping
    public List<TrackDto> getTracks() {
        return trackRepo.findAllWithHolder().stream().map(TrackDto::from).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrackDto> getTrack(@PathVariable Long id) {
        return trackRepo.findByIdWithHolder(id)
                .map(TrackDto::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
