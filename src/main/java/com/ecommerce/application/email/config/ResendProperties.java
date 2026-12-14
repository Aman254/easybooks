package com.ecommerce.application.email.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@Validated
@ConfigurationProperties(prefix = "app.email.resend")
public record ResendProperties(

        @NotBlank
        String apiKey,

        @NotBlank
        String fromEmail,

        @NotNull
        URI baseUrl
) {

    @Override
    public String toString() {
        return "ResendProperties[REDACTED]";
    }
}
