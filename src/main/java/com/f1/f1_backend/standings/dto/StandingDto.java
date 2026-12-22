package com.f1.f1_backend.standings.dto;

public record StandingDto(
        Integer position,
        Long entityId,
        String name,
        String teamName,   // null for constructor standings
        Double points
) {}
