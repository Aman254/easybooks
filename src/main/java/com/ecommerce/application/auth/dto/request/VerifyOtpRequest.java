package com.ecommerce.application.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyOtpRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "OTP is required")
        @Pattern(
                regexp = "[0-9]{6,8}",
                message = "Invalid OTP format"
        )
        String otp
) {

    @Override
    public String toString() {
        return "VerifyOtpRequest[REDACTED]";
    }
}
