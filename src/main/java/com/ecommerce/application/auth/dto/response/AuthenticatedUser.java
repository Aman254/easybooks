package com.ecommerce.application.auth.dto.response;

import com.ecommerce.application.user.enums.Role;

import java.util.UUID;

public record AuthenticatedUser(
        UUID id,
        String firstName,
        String lastName,
        String email,
        Role role,
        boolean emailVerified
) {
}