package com.ecommerce.application.auth.session;

import com.ecommerce.application.auth.dto.response.LoginResponse;

import java.time.Instant;

public record LoginResult(

        LoginResponse response,

        String refreshToken,

        Instant refreshTokenExpiresAt

) {

    @Override
    public String toString() {
        return "LoginResult[REDACTED]";
    }
}