package com.ecommerce.application.auth.otp;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class OtpRedisKeys {

    private static final String PREFIX = "easybooks:auth:otp:";

    private final OtpHasher otpHasher;


    public String challenge(OtpPurpose purpose, String email) {
        return PREFIX
                + purposeName(purpose)
                + ":"
                + otpHasher.hashEmail(email);
    }

    public String cooldown(OtpPurpose purpose, String email) {
        return PREFIX
                + "cooldown:"
                + purposeName(purpose)
                + ":"
                + otpHasher.hashEmail(email);
    }

    public String emailRateLimit(String email) {
        return PREFIX
                + "rate:email:"
                + otpHasher.hashEmail(email);
    }

    public String ipRateLimit(String ipAddress) {
        return PREFIX
                + "rate:ip:"
                + otpHasher.hashIp(ipAddress);
    }

    public String verificationRateLimit(
            OtpPurpose purpose,
            String email
    ) {
        return PREFIX
                + "verify:"
                + purposeName(purpose)
                + ":"
                + otpHasher.hashEmail(email);
    }

    private String purposeName(OtpPurpose purpose) {
        return purpose.name().toLowerCase(Locale.ROOT);
    }

    public String registrationToken(String tokenHash) {

        return "easybooks:auth:registration:token:"
                + tokenHash;
    }

    public String passwordResetToken(String tokenHash) {

        return "easybooks:auth:password-reset:token:"
                + tokenHash;
    }
}