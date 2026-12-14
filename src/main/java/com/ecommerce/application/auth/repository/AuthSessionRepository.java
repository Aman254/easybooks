package com.ecommerce.application.auth.repository;

import com.ecommerce.application.auth.entity.AuthSession;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;
import java.time.Instant;

public interface AuthSessionRepository
        extends JpaRepository<AuthSession, UUID> {

    Optional<AuthSession> findByUser_Id(UUID userId);

    Optional<AuthSession> findByRefreshTokenHash(
            String refreshTokenHash
    );

    boolean existsByIdAndUser_Id(UUID id, UUID userId);

    boolean existsByIdAndUser_IdAndExpiresAtAfter(
            UUID id,
            UUID userId,
            Instant now
    );

    @Query("""
            SELECT s.user.id
            FROM AuthSession s
            WHERE s.refreshTokenHash = :tokenHash
            """)
    Optional<UUID> findUserIdByRefreshTokenHash(
            @Param("tokenHash") String tokenHash
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT s
            FROM AuthSession s
            WHERE s.user.id = :userId
            AND s.refreshTokenHash = :tokenHash
            """)
    Optional<AuthSession> findSessionForRefresh(
            @Param("userId") UUID userId,
            @Param("tokenHash") String tokenHash
    );
}