package com.ecommerce.application.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(

        @NotBlank
        @Size(max = 64)
        String currentPassword,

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
        return "ChangePasswordRequest[REDACTED]";
    }
}