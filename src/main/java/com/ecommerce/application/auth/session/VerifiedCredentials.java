package com.ecommerce.application.auth.session;

import java.util.UUID;

public record VerifiedCredentials(
        UUID userId,
        String passwordHash
) {

    @Override
    public String toString() {
        return "VerifiedCredentials[userId=" + userId
                + ", passwordHash=[REDACTED]]";
    }
}