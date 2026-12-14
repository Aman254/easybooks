package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.config.SessionProperties;
import com.ecommerce.application.auth.dto.response.AuthenticatedUser;
import com.ecommerce.application.auth.dto.response.LoginResponse;
import com.ecommerce.application.auth.entity.AuthSession;
import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.jwt.JwtService;
import com.ecommerce.application.auth.repository.AuthSessionRepository;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.auth.session.LoginResult;
import com.ecommerce.application.auth.session.RefreshTokenGenerator;
import com.ecommerce.application.auth.session.RefreshTokenHasher;
import com.ecommerce.application.auth.session.VerifiedCredentials;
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

    private final UserCredentialRepository userCredentialRepository;

    private final AuthSessionRepository authSessionRepository;

    private final RefreshTokenGenerator refreshTokenGenerator;

    private final RefreshTokenHasher refreshTokenHasher;

    private final SessionProperties sessionProperties;

    private final JwtService jwtService;

    @Transactional
    public LoginResult createSession(
            VerifiedCredentials verifiedCredentials
    ) {

        UUID userId = verifiedCredentials.userId();

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.INVALID_CREDENTIALS
                        )
                );

        UserCredential currentCredential =
                userCredentialRepository.findById(userId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.INVALID_CREDENTIALS
                                )
                        );

        if (!currentCredential.getPasswordHash()
                .equals(verifiedCredentials.passwordHash())) {

            throw new BusinessException(
                    ErrorCode.INVALID_CREDENTIALS
            );
        }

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

        AuthenticatedUser authenticatedUser =
                new AuthenticatedUser(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getRole(),
                        user.isEmailVerified()
                );

        String accessToken = jwtService.generateAccessToken(
                authenticatedUser,
                savedSession.getId()
        );

        LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpirationInSeconds(),
                authenticatedUser
        );

        return new LoginResult(
                response,
                refreshToken,
                expiresAt
        );
    }
}