package com.ecommerce.application.auth.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.core.OAuth2Error;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.ecommerce.application.auth.jwt.JwtSessionValidator;

import java.util.Base64;

@Configuration
@EnableConfigurationProperties({JwtProperties.class, SessionProperties.class})
public class JwtConfig {

    @Bean
    public SecretKey jwtSigningKey(JwtProperties properties) {

        byte[] secretBytes;

        try {

            secretBytes = Base64.getDecoder()
                    .decode(properties.secret());

        } catch (IllegalArgumentException exception) {

            throw new IllegalStateException(
                    "JWT secret must be valid Base64",
                    exception
            );
        }

        if (secretBytes.length < 32) {

            throw new IllegalStateException(
                    "JWT secret must contain at least 32 bytes"
            );
        }

        if (properties.accessTokenExpiration().isZero()
                || properties.accessTokenExpiration().isNegative()) {

            throw new IllegalStateException(
                    "JWT expiration must be positive"
            );
        }

        return new SecretKeySpec(
                secretBytes,
                "HmacSHA256"
        );
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSigningKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSigningKey)
        );
    }

    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey jwtSigningKey,
            JwtProperties properties,
            JwtSessionValidator jwtSessionValidator
    ) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSigningKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(
                        properties.issuer()
                );

        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {

            if (jwt.getAudience() != null
                    && jwt.getAudience()
                    .contains(properties.audience())) {

                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Invalid token audience",
                            null
                    )
            );
        };

        OAuth2TokenValidator<Jwt> expirationValidator = jwt -> {

            if (jwt.getExpiresAt() != null) {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Missing token expiration",
                            null
                    )
            );
        };

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator,
                        expirationValidator,
                        jwtSessionValidator
                )
        );

        return decoder;
    }
}