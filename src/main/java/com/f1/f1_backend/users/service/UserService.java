package com.f1.f1_backend.users.service;

import com.f1.f1_backend.drivers.repository.DriverRepository;
import com.f1.f1_backend.teams.repository.TeamRepository;
import com.f1.f1_backend.users.dto.UpdateProfileRequest;
import com.f1.f1_backend.users.dto.UserProfileDto;
import com.f1.f1_backend.users.model.User;
import com.f1.f1_backend.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;
    private final DriverRepository driverRepo;
    private final TeamRepository teamRepo;

    public UserProfileDto getProfile(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return toDto(user);
    }

    @Transactional
    public UserProfileDto updateProfile(String email, UpdateProfileRequest req) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        if (req.getUsername() != null && !req.getUsername().isBlank()) {
            if (!req.getUsername().equals(user.getDisplayName())
                    && userRepo.existsByDisplayName(req.getUsername())) {
                throw new IllegalArgumentException("Username is already taken");
            }
            user.setDisplayName(req.getUsername());
        }

        if (req.getFavoriteDriverId() != null) {
            user.setFavoriteDriver(driverRepo.findById(req.getFavoriteDriverId())
                    .orElseThrow(() -> new NoSuchElementException("Driver not found: " + req.getFavoriteDriverId())));
        }

        if (req.getFavoriteTeamId() != null) {
            user.setFavoriteTeam(teamRepo.findById(req.getFavoriteTeamId())
                    .orElseThrow(() -> new NoSuchElementException("Team not found: " + req.getFavoriteTeamId())));
        }

        return toDto(userRepo.save(user));
    }

    private static UserProfileDto toDto(User user) {
        Long driverId = user.getFavoriteDriver() != null ? user.getFavoriteDriver().getDriverId() : null;
        String driverName = user.getFavoriteDriver() != null
                ? user.getFavoriteDriver().getFirstName() + " " + user.getFavoriteDriver().getLastName()
                : null;
        Long teamId = user.getFavoriteTeam() != null ? user.getFavoriteTeam().getTeamId() : null;
        String teamName = user.getFavoriteTeam() != null ? user.getFavoriteTeam().getName() : null;

        return new UserProfileDto(
                user.getUserId(),
                user.getDisplayName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getLastLogin(),
                driverId,
                driverName,
                teamId,
                teamName
        );
    }
}
