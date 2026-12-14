package com.ecommerce.application.auth.dto.response;

public record VerifyOtpResponse(
        String message,
        String registrationToken,
        long expiresIn
) {

    @Override
    public String toString() {
        return "VerifyOtpResponse[REDACTED]";
    }
}