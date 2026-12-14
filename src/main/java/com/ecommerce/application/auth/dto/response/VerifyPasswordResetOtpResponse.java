package com.ecommerce.application.auth.dto.response;

public record VerifyPasswordResetOtpResponse(
        String message,
        String passwordResetToken,
        long expiresIn
) {

    @Override
    public String toString() {
        return "VerifyPasswordResetOtpResponse[" +
                "message=" + message +
                ", passwordResetToken=[REDACTED]" +
                ", expiresIn=" + expiresIn +
                "]";
    }
}