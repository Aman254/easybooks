package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.response.AuthenticatedUser;
import com.ecommerce.application.auth.dto.response.LoginResponse;
import com.ecommerce.application.auth.entity.AuthSession;
import com.ecommerce.application.auth.jwt.JwtService;
import com.ecommerce.application.auth.repository.AuthSessionRepository;
import com.ecommerce.application.auth.session.LoginResult;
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
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RefreshService {

    private static final Pattern REFRESH_TOKEN_PATTERN =
            Pattern.compile("[A-Za-z0-9_-]{43}");

    private final AuthSessionRepository authSessionRepository;

    private final UserRepository userRepository;

    private final RefreshTokenGenerator refreshTokenGenerator;

    private final RefreshTokenHasher refreshTokenHasher;

    private final JwtService jwtService;

    @Transactional
    public LoginResult refresh(String refreshToken) {

        if (refreshToken == null
                || !REFRESH_TOKEN_PATTERN
                .matcher(refreshToken)
                .matches()) {

            throw invalidRefreshToken();
        }

        String tokenHash =
                refreshTokenHasher.hash(refreshToken);

        UUID userId = authSessionRepository
                .findUserIdByRefreshTokenHash(tokenHash)
                .orElseThrow(this::invalidRefreshToken);

        User user = userRepository
                .findByIdForUpdate(userId)
                .orElseThrow(this::invalidRefreshToken);

        AuthSession session = authSessionRepository
                .findSessionForRefresh(userId, tokenHash)
                .orElseThrow(this::invalidRefreshToken);

        if (session.isExpired(Instant.now())) {

            throw invalidRefreshToken();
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

        String newRefreshToken =
                refreshTokenGenerator.generate();

        String newRefreshTokenHash =
                refreshTokenHasher.hash(newRefreshToken);

        session.rotateRefreshToken(newRefreshTokenHash);

        AuthenticatedUser authenticatedUser =
                new AuthenticatedUser(
                        user.getId(),
                        user.getFirstName(),
                        user.getLastName(),
                        user.getEmail(),
                        user.getRole(),
                        user.isEmailVerified()
                );

        String accessToken =
                jwtService.generateAccessToken(
                        authenticatedUser,
                        session.getId()
                );

        LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpirationInSeconds(),
                authenticatedUser
        );

        return new LoginResult(
                response,
                newRefreshToken,
                session.getExpiresAt()
        );
    }

    private BusinessException invalidRefreshToken() {

        return new BusinessException(
                ErrorCode.INVALID_REFRESH_TOKEN
        );
    }
}