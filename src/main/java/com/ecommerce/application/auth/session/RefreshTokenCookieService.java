package com.ecommerce.application.auth.session;

import com.ecommerce.application.auth.config.SessionProperties;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class RefreshTokenCookieService {

    public static final String COOKIE_NAME = "refresh_token";

    private static final String COOKIE_PATH = "/api/v1/auth";

    private final SessionProperties sessionProperties;

    public ResponseCookie createCookie(
            String refreshToken,
            Instant expiresAt
    ) {

        Duration maxAge = Duration.between(
                Instant.now(),
                expiresAt
        );

        if (maxAge.isNegative()) {
            maxAge = Duration.ZERO;
        }

        return ResponseCookie
                .from(COOKIE_NAME, refreshToken)
                .httpOnly(true)
                .secure(sessionProperties.cookieSecure())
                .sameSite("Strict")
                .path(COOKIE_PATH)
                .maxAge(maxAge)
                .build();
    }

    public ResponseCookie clearCookie() {

        return ResponseCookie
                .from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(sessionProperties.cookieSecure())
                .sameSite("Strict")
                .path(COOKIE_PATH)
                .maxAge(Duration.ZERO)
                .build();
    }
}