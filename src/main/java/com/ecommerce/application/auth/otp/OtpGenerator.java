package com.ecommerce.application.auth.otp;

import com.ecommerce.application.auth.config.OtpProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
@RequiredArgsConstructor
public class OtpGenerator {

    private final OtpProperties properties;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generate() {

        StringBuilder otp = new StringBuilder();

        for (int i = 0; i < properties.length(); i++) {
            int digit = secureRandom.nextInt(10);
            otp.append(digit);
        }

        return otp.toString();
    }
}