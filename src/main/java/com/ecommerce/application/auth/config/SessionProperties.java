package com.ecommerce.application.auth.config;

import jakarta.validation.constraints.NotNull;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.auth.session")
public record SessionProperties(

        @NotNull
        Duration expiration,

        boolean cookieSecure

) {

    public SessionProperties {

        if (expiration == null
                || expiration.isZero()
                || expiration.isNegative()) {

            throw new IllegalArgumentException(
                    "Session expiration must be positive"
            );
        }
    }
}