package com.ecommerce.application.auth.dto.response;

public record LoginResponse(

        String accessToken,

        String tokenType,

        long expiresIn,

        AuthenticatedUser user

) {

    @Override
    public String toString() {
        return "LoginResponse[REDACTED]";
    }
}