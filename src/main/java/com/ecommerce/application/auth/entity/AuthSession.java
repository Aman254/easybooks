package com.ecommerce.application.auth.entity;

import com.ecommerce.application.user.entity.User;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auth_sessions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @Column(
            name = "refresh_token_hash",
            nullable = false,
            unique = true,
            length = 64
    )
    private String refreshTokenHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public AuthSession(
            User user,
            String refreshTokenHash,
            Instant expiresAt
    ) {
        Instant now = Instant.now();

        this.user = user;
        this.refreshTokenHash = refreshTokenHash;
        this.createdAt = now;
        this.updatedAt = now;
        this.expiresAt = expiresAt;
    }

    public void rotateRefreshToken(String newTokenHash) {

        this.refreshTokenHash = newTokenHash;
        this.updatedAt = Instant.now();
    }

    public boolean isExpired(Instant now) {

        return !expiresAt.isAfter(now);
    }
}