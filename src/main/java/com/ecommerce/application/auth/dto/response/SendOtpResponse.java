package com.ecommerce.application.auth.dto.response;

public record SendOtpResponse(
        String message,
        long expiresIn,
        long resendAfter
) {
}
