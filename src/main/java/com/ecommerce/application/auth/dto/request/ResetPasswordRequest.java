package com.ecommerce.application.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @NotBlank
        @Email
        @Size(max = 255)
        String email,

        @NotBlank
        @Pattern(
                regexp = "[A-Za-z0-9_-]{43}",
                message = "Invalid password reset token format"
        )
        String passwordResetToken,

        @NotBlank
        @Size(
                min = 15,
                max = 64,
                message = "Password must contain 15 to 64 characters"
        )
        String newPassword

) {

    @Override
    public String toString() {
        return "ResetPasswordRequest[REDACTED]";
    }
}