package com.f1.f1_backend.users.dto;

import java.time.LocalDateTime;

public record UserProfileDto(
        Long userId,
        String username,
        String email,
        LocalDateTime createdAt,
        LocalDateTime lastLogin,
        Long favoriteDriverId,
        String favoriteDriverName,
        Long favoriteTeamId,
        String favoriteTeamName
) {}
