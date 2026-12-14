package com.ecommerce.application.auth.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.auth.otp")
public record OtpProperties(

        @Min(6)
        @Max(8)
        int length,

        @NotNull
        Duration expiration,

        @Min(1)
        int maxVerificationAttemptsPerWindow,

        @Min(1)
        int maxAttempts,

        @NotNull
        Duration passwordResetTokenExpiration,

        @NotNull
        Duration resendCooldown,

        @Min(1)
        int maxRequestsPerEmail,

        @Min(1)
        int maxRequestsPerIp,

        @NotNull
        Duration rateLimitWindow,

        @NotNull
        Duration registrationTokenExpiration,

        @NotBlank
        String hmacSecret

) {

    @Override
    public String toString() {
        return "OtpProperties[REDACTED]";
    }
}