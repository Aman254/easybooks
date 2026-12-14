package com.ecommerce.application.auth.otp;

import com.ecommerce.application.auth.config.OtpProperties;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.HexFormat;

@Component
public class OtpHasher {

    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKeySpec secretKey;

    public OtpHasher(OtpProperties properties) {

        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder()
                    .decode(properties.hmacSecret());
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "OTP HMAC secret must be valid Base64"
            );
        }

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "OTP HMAC secret must be at least 256 bits"
            );
        }

        this.secretKey = new SecretKeySpec(
                keyBytes,
                ALGORITHM
        );
    }

    public String hash(
            OtpPurpose purpose,
            String email,
            String challengeId,
            String otp
    ) {
        String payload = String.join(
                ":",
                "otp",
                purpose.name(),
                challengeId,
                otp,
                email
        );

        return computeHmac(payload);
    }

    public String hashEmail(String email) {
        return computeHmac("email:" + email);
    }

    public String hashIp(String ipAddress) {
        return computeHmac("ip:" + ipAddress);
    }

    private String computeHmac(String payload) {

        try {
            Mac mac = Mac.getInstance(ALGORITHM);

            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                    payload.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(
                    "Failed to compute HMAC",
                    exception
            );
        }
    }
}