package com.ecommerce.application.auth.otp;

public record OtpChallenge(
        String challengeId,
        String otpHash,
        int attempts
) {

    @Override
    public String toString() {
        return "OtpChallenge[REDACTED]";
    }
}