package com.ecommerce.application.email.service;

import com.ecommerce.application.email.config.ResendProperties;
import com.ecommerce.application.email.dto.ResendEmailRequest;
import com.ecommerce.application.email.dto.ResendEmailResponse;
import com.ecommerce.application.email.exception.EmailDeliveryException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.stream.Stream;

@Slf4j
@Service
public class ResendEmailService implements EmailService {

    private final RestClient resendRestClient;
    private final ResendProperties properties;

    public ResendEmailService(
            @Qualifier("resendRestClient") RestClient resendRestClient,
            ResendProperties properties
    ) {
        this.resendRestClient = resendRestClient;
        this.properties = properties;
    }

    @Override
    public void sendEmail(String to, String subject, String html) {

        boolean hasInvalidParam = Stream.of(to, subject, html)
                .anyMatch(s -> s == null || s.isBlank());

        if (hasInvalidParam) {
            throw new IllegalArgumentException(
                    "Email parameters must not be null or blank"
            );
        }

        ResendEmailRequest request = new ResendEmailRequest(
                properties.fromEmail(),
                List.of(to),
                subject,
                html
        );

        try {
            ResendEmailResponse response = resendRestClient
                    .post()
                    .uri("/emails")
                    .body(request)
                    .retrieve()
                    .body(ResendEmailResponse.class);

            if (response == null
                    || response.id() == null
                    || response.id().isBlank()) {

                log.error("Email provider returned an invalid response");

                throw new EmailDeliveryException(
                        "Email provider returned an invalid response"
                );
            }

            log.debug("Email request accepted by provider");

        } catch (RestClientResponseException exception) {

            log.error(
                    "Email provider returned HTTP status: {}",
                    exception.getStatusCode().value()
            );

            throw new EmailDeliveryException(
                    "Email provider rejected the request"
            );

        } catch (ResourceAccessException exception) {

            log.error(
                    "Email provider communication failed: {}",
                    exception.getClass().getSimpleName()
            );

            throw new EmailDeliveryException(
                    "Unable to communicate with email provider"
            );

        } catch (RestClientException exception) {

            log.error(
                    "Unexpected email client failure: {}",
                    exception.getClass().getSimpleName()
            );

            throw new EmailDeliveryException(
                    "Failed to process email request"
            );
        }
    }
}