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

    ACCESS_DENIED(
            HttpStatus.FORBIDDEN,
            "Access denied"
    ),

    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
    );

    private final HttpStatus status;
    private final String message;

}
