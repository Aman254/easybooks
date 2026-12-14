package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.config.SessionProperties;
import com.ecommerce.application.auth.entity.AuthSession;
import com.ecommerce.application.auth.repository.AuthSessionRepository;
import com.ecommerce.application.auth.session.CreatedSession;
import com.ecommerce.application.auth.session.RefreshTokenGenerator;
import com.ecommerce.application.auth.session.RefreshTokenHasher;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.enums.UserStatus;
import com.ecommerce.application.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final UserRepository userRepository;

    private final AuthSessionRepository authSessionRepository;

    private final RefreshTokenGenerator refreshTokenGenerator;

    private final RefreshTokenHasher refreshTokenHasher;

    private final SessionProperties sessionProperties;

    @Transactional
    public CreatedSession createSession(UUID userId) {

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.USER_NOT_FOUND
                        )
                );

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(
                    ErrorCode.ACCOUNT_NOT_ACTIVE
            );
        }

        if (!user.isEmailVerified()) {
            throw new BusinessException(
                    ErrorCode.EMAIL_NOT_VERIFIED
            );
        }

        authSessionRepository.findByUser_Id(userId)
                .ifPresent(existingSession -> {

                    authSessionRepository.delete(existingSession);

                    authSessionRepository.flush();
                });

        String refreshToken =
                refreshTokenGenerator.generate();

        String refreshTokenHash =
                refreshTokenHasher.hash(refreshToken);

        Instant now = Instant.now();

        Instant expiresAt = now.plus(
                sessionProperties.expiration()
        );

        AuthSession session = new AuthSession(
                user,
                refreshTokenHash,
                expiresAt
        );

        AuthSession savedSession =
                authSessionRepository.save(session);

        user.setLastLoginAt(now);

        return new CreatedSession(
                savedSession.getId(),
                refreshToken,
                expiresAt
        );
    }
}