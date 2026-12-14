package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.repository.AuthSessionRepository;
import com.ecommerce.application.auth.session.RefreshTokenHasher;
import com.ecommerce.application.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class LogoutService {

    private static final Pattern REFRESH_TOKEN_PATTERN =
            Pattern.compile("[A-Za-z0-9_-]{43}");

    private final AuthSessionRepository authSessionRepository;

    private final UserRepository userRepository;

    private final RefreshTokenHasher refreshTokenHasher;

    @Transactional
    public void logout(String refreshToken) {

        if (refreshToken == null
                || !REFRESH_TOKEN_PATTERN
                .matcher(refreshToken)
                .matches()) {

            return;
        }

        String tokenHash =
                refreshTokenHasher.hash(refreshToken);

        UUID userId = authSessionRepository
                .findUserIdByRefreshTokenHash(tokenHash)
                .orElse(null);

        if (userId == null) {
            return;
        }

        if (userRepository.findByIdForUpdate(userId)
                .isEmpty()) {

            return;
        }

        authSessionRepository
                .findSessionForRefresh(userId, tokenHash)
                .ifPresent(authSessionRepository::delete);
    }
}