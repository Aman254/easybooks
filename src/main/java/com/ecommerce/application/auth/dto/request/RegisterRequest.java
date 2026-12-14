package com.ecommerce.application.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Password is required")
        @Size(
                min = 15,
                max = 64,
                message = "Password must be between 15 and 64 characters"
        )
        String password,

        @NotBlank(message = "Registration token is required")
        @Pattern(
                regexp = "[A-Za-z0-9_-]{43}",
                message = "Invalid registration token format"
        )
        String registrationToken

) {

    @Override
    public String toString() {
        return "RegisterRequest[REDACTED]";
    }
}