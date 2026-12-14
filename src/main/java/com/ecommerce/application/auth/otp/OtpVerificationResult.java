package com.ecommerce.application.auth.otp;

public enum OtpVerificationResult {
    SUCCESS,
    EXPIRED,
    INVALID_OTP,
    MAX_ATTEMPTS_EXCEEDED,
    CHALLENGE_CHANGED,
    VERIFICATION_RATE_LIMIT_EXCEEDED;

    public static OtpVerificationResult fromCode(long code) {
        return switch ((int) code) {
            case 0 -> SUCCESS;
            case 1 -> EXPIRED;
            case 2 -> INVALID_OTP;
            case 3 -> MAX_ATTEMPTS_EXCEEDED;
            case 4 -> CHALLENGE_CHANGED;
            case 5 -> VERIFICATION_RATE_LIMIT_EXCEEDED;

            default -> throw new IllegalStateException(
                    "Unexpected OTP verification result: " + code
            );
        };
    }
}
