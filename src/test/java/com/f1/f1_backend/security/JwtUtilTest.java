package com.f1.f1_backend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link JwtUtil}.
 *
 * No Spring context — JwtUtil is instantiated directly and its @Value fields are
 * injected via ReflectionTestUtils so the tests run fast and in isolation.
 *
 * Test plan (5 tests):
 *   1. generateToken — subject claim equals the email supplied
 *   2. generateToken — user_id claim equals the userId supplied
 *   3. generateToken — username claim equals the displayName supplied
 *   4. isTokenValid  — returns true when token is fresh and email matches
 *   5. isTokenValid  — returns false when email does not match the token subject
 */
class JwtUtilTest {

    // Base64 of "test-secret-key-for-apex-f1-tests-must-be-long-enough"  (≥ 32 bytes)
    private static final String TEST_SECRET =
            "dGVzdC1zZWNyZXQta2V5LWZvci1hcGV4LWYxLXRlc3RzLW11c3QtYmUtbG9uZy1lbm91Z2g=";
    private static final long EXPIRATION_MS = 86_400_000L; // 24 h

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expirationMs", EXPIRATION_MS);
    }

    // ── Test 1 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("generateToken: JWT subject equals the email passed in")
    void generateToken_subjectIsEmail() {
        String token = jwtUtil.generateToken(1L, "verstappen", "max@redbull.com");

        assertThat(jwtUtil.extractEmail(token)).isEqualTo("max@redbull.com");
    }

    // ── Test 2 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("generateToken: user_id claim equals the userId passed in")
    void generateToken_userIdClaimIsCorrect() {
        String token = jwtUtil.generateToken(42L, "hamilton", "lewis@mercedes.com");

        assertThat(jwtUtil.extractUserId(token)).isEqualTo(42L);
    }

    // ── Test 3 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("generateToken: username claim equals the displayName passed in")
    void generateToken_displayNameClaimIsCorrect() {
        String token = jwtUtil.generateToken(7L, "hamilton", "lewis@mercedes.com");

        assertThat(jwtUtil.extractDisplayName(token)).isEqualTo("hamilton");
    }

    // ── Test 4 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("isTokenValid: returns true for a fresh token when email matches")
    void isTokenValid_freshTokenMatchingEmail_returnsTrue() {
        String token = jwtUtil.generateToken(1L, "norris", "lando@mclaren.com");

        assertThat(jwtUtil.isTokenValid(token, "lando@mclaren.com")).isTrue();
    }

    // ── Test 5 ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("isTokenValid: returns false when email does not match the token subject")
    void isTokenValid_emailMismatch_returnsFalse() {
        String token = jwtUtil.generateToken(1L, "norris", "lando@mclaren.com");

        // Token was issued for lando@mclaren.com, but we validate against a different email
        assertThat(jwtUtil.isTokenValid(token, "wrong@email.com")).isFalse();
    }
}
