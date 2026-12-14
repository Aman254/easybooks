package com.ecommerce.application.auth.session;

import java.time.Instant;
import java.util.UUID;

public record CreatedSession(

        UUID sessionId,

        String refreshToken,

        Instant expiresAt

) {

    @Override
    public String toString() {
        return "CreatedSession[REDACTED]";
    }
}