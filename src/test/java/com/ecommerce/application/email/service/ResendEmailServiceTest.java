package com.ecommerce.application.email.service;

import com.ecommerce.application.email.config.ResendProperties;
import com.ecommerce.application.email.exception.EmailDeliveryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.SocketTimeoutException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class ResendEmailServiceTest {

    private MockRestServiceServer mockServer;
    private ResendEmailService emailService;

    private static final String BASE_URL =
            "https://api.resend.com";

    private static final String RECIPIENT =
            "test@example.com";

    private static final String SUBJECT =
            "EasyBooks Verification";

    private static final String HTML =
            "<p>Your verification code is 482913</p>";

    @BeforeEach
    void setUp() {

        ResendProperties properties = new ResendProperties(
                "test-api-key",
                "onboarding@resend.dev",
                URI.create(BASE_URL)
        );

        RestClient.Builder builder = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader(
                        "Authorization",
                        "Bearer test-api-key"
                )
                .defaultHeader(
                        "Content-Type",
                        MediaType.APPLICATION_JSON_VALUE
                );

        mockServer = MockRestServiceServer
                .bindTo(builder)
                .build();

        emailService = new ResendEmailService(
                builder.build(),
                properties
        );
    }

    @Test
    void shouldSendEmailSuccessfully() {

        mockServer.expect(requestTo(BASE_URL + "/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(
                        "Authorization",
                        "Bearer test-api-key"
                ))
                .andExpect(content().contentType(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(content().json("""
                        {
                            "from": "onboarding@resend.dev",
                            "to": ["test@example.com"],
                            "subject": "EasyBooks Verification",
                            "html": "<p>Your verification code is 482913</p>"
                        }
                        """))
                .andRespond(withSuccess(
                        """
                                {
                                    "id": "test-email-id"
                                }
                                """,
                        MediaType.APPLICATION_JSON
                ));

        assertThatCode(() ->
                emailService.sendEmail(
                        RECIPIENT,
                        SUBJECT,
                        HTML
                )
        ).doesNotThrowAnyException();

        mockServer.verify();
    }

    @Test
    void shouldRejectNullRecipient() {

        assertThatThrownBy(() ->
                emailService.sendEmail(null, SUBJECT, HTML)
        ).isInstanceOf(IllegalArgumentException.class);

        mockServer.verify();
    }

    @Test
    void shouldRejectBlankSubject() {

        assertThatThrownBy(() ->
                emailService.sendEmail(RECIPIENT, " ", HTML)
        ).isInstanceOf(IllegalArgumentException.class);

        mockServer.verify();
    }

    @Test
    void shouldRejectBlankHtml() {

        assertThatThrownBy(() ->
                emailService.sendEmail(RECIPIENT, SUBJECT, "")
        ).isInstanceOf(IllegalArgumentException.class);

        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionWhenResponseIdIsMissing() {

        mockServer.expect(requestTo(BASE_URL + "/emails"))
                .andRespond(withSuccess(
                        "{}",
                        MediaType.APPLICATION_JSON
                ));

        assertThatThrownBy(() ->
                emailService.sendEmail(RECIPIENT, SUBJECT, HTML)
        ).isInstanceOf(EmailDeliveryException.class);

        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionWhenProviderReturnsForbidden() {

        mockServer.expect(requestTo(BASE_URL + "/emails"))
                .andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThatThrownBy(() ->
                emailService.sendEmail(RECIPIENT, SUBJECT, HTML)
        ).isInstanceOf(EmailDeliveryException.class);

        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionWhenRateLimitExceeded() {

        mockServer.expect(requestTo(BASE_URL + "/emails"))
                .andRespond(withStatus(
                        HttpStatus.TOO_MANY_REQUESTS
                ));

        assertThatThrownBy(() ->
                emailService.sendEmail(RECIPIENT, SUBJECT, HTML)
        ).isInstanceOf(EmailDeliveryException.class);

        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionWhenProviderReturnsServerError() {

        mockServer.expect(requestTo(BASE_URL + "/emails"))
                .andRespond(withServerError());

        assertThatThrownBy(() ->
                emailService.sendEmail(RECIPIENT, SUBJECT, HTML)
        ).isInstanceOf(EmailDeliveryException.class);

        mockServer.verify();
    }

    @Test
    void shouldThrowExceptionWhenNetworkTimesOut() {

        mockServer.expect(requestTo(BASE_URL + "/emails"))
                .andRespond(request -> {
                    throw new SocketTimeoutException(
                            "Simulated network timeout"
                    );
                });

        assertThatThrownBy(() ->
                emailService.sendEmail(RECIPIENT, SUBJECT, HTML)
        ).isInstanceOf(EmailDeliveryException.class);

        mockServer.verify();
    }
}