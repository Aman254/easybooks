package com.ecommerce.application.email.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThatCode;

@SpringBootTest
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(
        named = "RUN_EMAIL_SMOKE_TEST",
        matches = "true"
)
class ResendEmailSmokeTest {

    @Autowired
    private EmailService emailService;

    @Test
    void shouldSendEmailSuccessfully() {

        String recipient = System.getenv("EMAIL_TEST_RECIPIENT");

        assertThatCode(() -> emailService.sendEmail(
                recipient,
                "EasyBooks - Email Integration Test",
                """
                        <h1>Welcome to EasyBooks!</h1>
                        <p>Our email integration is working successfully.</p>
                        <p>Your sample verification code is <strong>482913</strong>.</p>
                        """
        )).doesNotThrowAnyException();
    }
}