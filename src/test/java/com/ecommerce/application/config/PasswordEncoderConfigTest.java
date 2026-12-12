package com.ecommerce.application.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordEncoderConfigTest {

    private final PasswordEncoder passwordEncoder =
            new PasswordEncoderConfig().passwordEncoder();

    @Test
    void shouldEncodePassword() {
        String rawPassword = "MySecurePassword123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertThat(encodedPassword)
                .isNotBlank()
                .isNotEqualTo(rawPassword)
                .startsWith("$argon2id$");
    }

    @Test
    void shouldMatchCorrectPassword() {
        String rawPassword = "MySecurePassword123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertThat(passwordEncoder.matches(rawPassword, encodedPassword))
                .isTrue();
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String encodedPassword =
                passwordEncoder.encode("MySecurePassword123");

        assertThat(passwordEncoder.matches("WrongPassword123", encodedPassword))
                .isFalse();
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String rawPassword = "MySecurePassword123";

        String firstHash = passwordEncoder.encode(rawPassword);
        String secondHash = passwordEncoder.encode(rawPassword);

        assertThat(firstHash).isNotEqualTo(secondHash);

        assertThat(passwordEncoder.matches(rawPassword, firstHash))
                .isTrue();

        assertThat(passwordEncoder.matches(rawPassword, secondHash))
                .isTrue();
    }
}