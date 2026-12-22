package com.f1.f1_backend.users.controller;

import com.f1.f1_backend.users.dto.UpdateProfileRequest;
import com.f1.f1_backend.users.dto.UserProfileDto;
import com.f1.f1_backend.users.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/f1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** GET /f1/users/me — requires JWT */
    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getProfile(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getUsername()));
    }

    /** PUT /f1/users/me — update username / favorite driver / favorite team */
    @PutMapping("/me")
    public ResponseEntity<UserProfileDto> updateProfile(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(principal.getUsername(), request));
    }
}
