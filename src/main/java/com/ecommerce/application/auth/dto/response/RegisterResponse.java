package com.ecommerce.application.auth.dto.response;

import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        boolean emailVerified
) {

}
