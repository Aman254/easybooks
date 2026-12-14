package com.ecommerce.application.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    VALIDATION_FAILED(
            HttpStatus.BAD_REQUEST,
            "Request validation failed"
    ),

    EMAIL_ALREADY_EXISTS(
            HttpStatus.CONFLICT,
            "An account with this email already exists"
    ),

    USER_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "User not found"
    ),

    INVALID_CREDENTIALS(
            HttpStatus.UNAUTHORIZED,
            "Invalid email or password"
    ),

    ACCOUNT_NOT_ACTIVE(
            HttpStatus.FORBIDDEN,
            "Account is not active"
    ),

    INVALID_CURRENT_PASSWORD(
            HttpStatus.BAD_REQUEST,
            "Current password is incorrect"
    ),

    NEW_PASSWORD_SAME_AS_CURRENT(
            HttpStatus.BAD_REQUEST,
            "New password must be different from current password"
    ),

    ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "Access denied"
    ),

    EMAIL_DELIVERY_FAILED(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Unable to send email. Please try again later"
    ),
    OTP_RESEND_COOLDOWN(
            HttpStatus.TOO_MANY_REQUESTS,
            "Please wait before requesting another OTP"
    ),

    OTP_EMAIL_RATE_LIMIT_EXCEEDED(
            HttpStatus.TOO_MANY_REQUESTS,
            "Too many OTP requests. Please try again later"
    ),

    OTP_IP_RATE_LIMIT_EXCEEDED(
            HttpStatus.TOO_MANY_REQUESTS,
            "Too many requests. Please try again later"
    ),
    OTP_INVALID_OR_EXPIRED(
            HttpStatus.BAD_REQUEST,
            "Invalid or expired verification code"
    ),

    OTP_MAX_ATTEMPTS_EXCEEDED(
            HttpStatus.TOO_MANY_REQUESTS,
            "Maximum OTP attempts exceeded. Request a new code"
    ),

    OTP_VERIFICATION_RATE_LIMIT_EXCEEDED(
            HttpStatus.TOO_MANY_REQUESTS,
            "Too many verification attempts. Please try again later"
    ),

    INVALID_REGISTRATION_TOKEN(
            HttpStatus.BAD_REQUEST,
            "Invalid or expired registration token. Please verify your email again"
    ),

    UNAUTHENTICATED(
            HttpStatus.UNAUTHORIZED,
            "Authentication is required"
    ),

    INVALID_REFRESH_TOKEN(
            HttpStatus.UNAUTHORIZED,
            "Invalid or expired refresh token"
    ),

    EMAIL_NOT_VERIFIED(
            HttpStatus.FORBIDDEN,
            "Please verify your email address"
    ),

    INVALID_PASSWORD_RESET_TOKEN(
            HttpStatus.BAD_REQUEST,
            "Invalid or expired password reset token"
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
    );


    private final HttpStatus status;
    private final String message;

}
