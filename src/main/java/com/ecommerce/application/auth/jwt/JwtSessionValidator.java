package com.ecommerce.application.auth.jwt;

import com.ecommerce.application.auth.repository.AuthSessionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtSessionValidator
        implements OAuth2TokenValidator<Jwt> {

    private final AuthSessionRepository authSessionRepository;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {

        String subject = jwt.getSubject();
        Object sessionClaim = jwt.getClaims().get("sid");

        if (subject == null
                || !(sessionClaim instanceof String sessionId)) {

            return invalidSession();
        }

        UUID userId;
        UUID sessionUuid;

        try {

            userId = UUID.fromString(subject);
            sessionUuid = UUID.fromString(sessionId);

        } catch (IllegalArgumentException exception) {

            return invalidSession();
        }

        boolean activeSession =
                authSessionRepository
                        .existsByIdAndUser_IdAndExpiresAtAfter(
                                sessionUuid,
                                userId,
                                Instant.now()
                        );

        if (!activeSession) {
            return invalidSession();
        }

        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult invalidSession() {

        OAuth2Error error = new OAuth2Error(
                "invalid_token",
                "Invalid or expired session",
                null
        );

        return OAuth2TokenValidatorResult.failure(error);
    }
}