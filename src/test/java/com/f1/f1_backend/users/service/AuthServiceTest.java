package com.f1.f1_backend.users.service;

import com.f1.f1_backend.security.JwtUtil;
import com.f1.f1_backend.users.dto.AuthResponse;
import com.f1.f1_backend.users.dto.LoginRequest;
import com.f1.f1_backend.users.dto.RegisterRequest;
import com.f1.f1_backend.users.model.User;
import com.f1.f1_backend.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthService}.
 *
 * All collaborators (UserRepository, PasswordEncoder, JwtUtil) are mocked.
 * No Spring context — tests run fast and are fully isolated.
 *
 * Test plan (4 tests):
 *   1. register — happy path: saves user and returns token + user info
 *   2. register — duplicate email: throws IllegalArgumentException
 *   3. login    — valid credentials: updates lastLogin and returns token + user info
 *   4. login    — wrong password: throws BadCredentialsException
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    // ── Shared fixtures ───────────────────────────────────────────────────────

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setUsername("verstappen");
        registerRequest.setEmail("max@redbull.com");
        registerRequest.setPassword("SuperSafe123!");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("max@redbull.com");
        loginRequest.setPassword("SuperSafe123!");

        savedUser = User.builder()
                .userId(1L)
                .displayName("verstappen")
                .email("max@redbull.com")
                .password("$2a$12$hashedpassword")
                .build();
    }

    // ── Test 1 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("register: saves new user and returns token with correct user info")
    void register_success_returnsTokenAndUserInfo() {
        when(userRepository.existsByEmail("max@redbull.com")).thenReturn(false);
        when(userRepository.existsByDisplayName("verstappen")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$12$hashedpassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateToken(1L, "verstappen", "max@redbull.com")).thenReturn("mock.jwt.token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getEmail()).isEqualTo("max@redbull.com");
        assertThat(response.getUsername()).isEqualTo("verstappen");
        assertThat(response.getUserId()).isEqualTo(1L);
        verify(userRepository).save(any(User.class));
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("register: throws IllegalArgumentException when email is already in use")
    void register_duplicateEmail_throwsIllegalArgument() {
        when(userRepository.existsByEmail("max@redbull.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email is already in use");

        verify(userRepository, never()).save(any());
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("login: valid credentials update lastLogin and return token with user info")
    void login_validCredentials_updatesLastLoginAndReturnsToken() {
        when(userRepository.findByEmail("max@redbull.com")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("SuperSafe123!", "$2a$12$hashedpassword")).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtUtil.generateToken(1L, "verstappen", "max@redbull.com")).thenReturn("mock.jwt.token");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getEmail()).isEqualTo("max@redbull.com");
        // lastLogin must have been set before save
        verify(userRepository).save(argThat(u -> u.getLastLogin() != null));
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("login: wrong password throws BadCredentialsException")
    void login_wrongPassword_throwsBadCredentials() {
        when(userRepository.findByEmail("max@redbull.com")).thenReturn(Optional.of(savedUser));
        when(passwordEncoder.matches("WrongPassword!", "$2a$12$hashedpassword")).thenReturn(false);

        loginRequest.setPassword("WrongPassword!");

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(BadCredentialsException.class);

        verify(jwtUtil, never()).generateToken(any(), any(), any());
    }
}
