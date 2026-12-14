package com.ecommerce.application.auth.otp;

public enum OtpIssueResult {

    SUCCESS,
    COOLDOWN_ACTIVE,
    EMAIL_RATE_LIMIT_EXCEEDED,
    IP_RATE_LIMIT_EXCEEDED;

    public static OtpIssueResult fromCode(long code) {

        return switch ((int) code) {
            case 0 -> SUCCESS;
            case 1 -> COOLDOWN_ACTIVE;
            case 2 -> EMAIL_RATE_LIMIT_EXCEEDED;
            case 3 -> IP_RATE_LIMIT_EXCEEDED;

            default -> throw new IllegalStateException(
                    "Unexpected OTP issue result: " + code
            );
        };
    }
}