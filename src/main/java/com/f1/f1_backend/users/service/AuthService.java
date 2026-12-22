package com.f1.f1_backend.users.service;

import com.f1.f1_backend.security.JwtUtil;
import com.f1.f1_backend.users.dto.AuthResponse;
import com.f1.f1_backend.users.dto.LoginRequest;
import com.f1.f1_backend.users.dto.RegisterRequest;
import com.f1.f1_backend.users.model.User;
import com.f1.f1_backend.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // -------------------------------------------------------------------------
    // UserDetailsService — called by JwtAuthFilter and DaoAuthenticationProvider.
    // Spring Security passes what we treat as the username; here that is email.
    // -------------------------------------------------------------------------

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No user found with email: " + email));
    }

    // -------------------------------------------------------------------------
    // Registration
    // -------------------------------------------------------------------------

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already in use");
        }
        if (userRepository.existsByDisplayName(request.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        User user = User.builder()
                .displayName(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                // createdAt handled by @CreationTimestamp; lastLogin stays null on register
                .build();

        user = userRepository.save(user);

        String token = jwtUtil.generateToken(
                user.getUserId(), user.getDisplayName(), user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .username(user.getDisplayName())
                .email(user.getEmail())
                .build();
    }

    // -------------------------------------------------------------------------
    // Login
    // -------------------------------------------------------------------------

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(
                user.getUserId(), user.getDisplayName(), user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getUserId())
                .username(user.getDisplayName())
                .email(user.getEmail())
                .build();
    }
}
