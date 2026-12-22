package com.f1.f1_backend.users.model;

import com.f1.f1_backend.drivers.models.Driver;
import com.f1.f1_backend.teams.models.Team;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * User entity implementing Spring Security's UserDetails.
 *
 * IMPORTANT — naming contract:
 *   • The DB column is "username" (display handle).
 *   • The Java field is named "displayName" so that Lombok's @Getter
 *     produces getDisplayName(), leaving getUsername() free to be
 *     overridden here to return the email address — the value Spring
 *     Security (and the JWT subject) treat as the principal identifier.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    /** Display handle stored in the "username" column. */
    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String displayName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "favorite_team_id")
    private Team favoriteTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "favorite_driver_id")
    private Driver favoriteDriver;

    // -------------------------------------------------------------------------
    // UserDetails — all methods implemented explicitly so this compiles and
    // works correctly regardless of Spring Security version (6.x or 7.x).
    // Lombok's @Getter covers getPassword() from the password field above.
    // -------------------------------------------------------------------------

    /** Principal identifier used by Spring Security and stored as JWT subject. */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
