package com.ecommerce.application.auth.otp;

import com.ecommerce.application.auth.config.OtpProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class OtpRedisRepository {

    private final StringRedisTemplate redisTemplate;
    private final OtpRedisKeys otpRedisKeys;
    private final OtpProperties properties;

    private final DefaultRedisScript<Long> issueOtpScript;
    private final DefaultRedisScript<Long> verifyOtpScript;

    private final DefaultRedisScript<Long> consumeRegistrationTokenScript;

    public OtpRedisRepository(
            StringRedisTemplate redisTemplate,
            OtpRedisKeys otpRedisKeys,
            OtpProperties properties,

            @Qualifier("issueOtpScript")
            DefaultRedisScript<Long> issueOtpScript,

            @Qualifier("verifyOtpScript")
            DefaultRedisScript<Long> verifyOtpScript,

            @Qualifier("consumeRegistrationTokenScript")
            DefaultRedisScript<Long> consumeRegistrationTokenScript
    ) {
        this.redisTemplate = redisTemplate;
        this.otpRedisKeys = otpRedisKeys;
        this.properties = properties;
        this.issueOtpScript = issueOtpScript;
        this.verifyOtpScript = verifyOtpScript;
        this.consumeRegistrationTokenScript =
                consumeRegistrationTokenScript;

        validateDuration(
                properties.expiration(),
                "OTP expiration"
        );

        validateDuration(
                properties.resendCooldown(),
                "OTP resend cooldown"
        );

        validateDuration(
                properties.rateLimitWindow(),
                "OTP rate limit window"
        );

        validateDuration(
                properties.registrationTokenExpiration(),
                "Registration token expiration"
        );
    }

    public OtpIssueResult issue(
            OtpPurpose purpose,
            String email,
            String ipAddress,
            String challengeId,
            String otpHash
    ) {

        List<String> keys = List.of(
                otpRedisKeys.challenge(purpose, email),
                otpRedisKeys.cooldown(purpose, email),
                otpRedisKeys.emailRateLimit(email),
                otpRedisKeys.ipRateLimit(ipAddress)
        );

        Long result = redisTemplate.execute(
                issueOtpScript,
                keys,
                challengeId,
                otpHash,
                String.valueOf(
                        properties.expiration().toSeconds()
                ),
                String.valueOf(
                        properties.resendCooldown().toSeconds()
                ),
                String.valueOf(
                        properties.maxRequestsPerEmail()
                ),
                String.valueOf(
                        properties.maxRequestsPerIp()
                ),
                String.valueOf(
                        properties.rateLimitWindow().toSeconds()
                )
        );

        if (result == null) {
            throw new IllegalStateException(
                    "OTP issuance script returned no result"
            );
        }

        return OtpIssueResult.fromCode(result);
    }

    public Optional<OtpChallenge> findChallenge(
            OtpPurpose purpose,
            String email
    ) {

        String key = otpRedisKeys.challenge(purpose, email);

        Map<Object, Object> fields =
                redisTemplate.opsForHash().entries(key);

        if (fields.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(
                new OtpChallenge(
                        (String) fields.get("challengeId"),
                        (String) fields.get("otpHash"),
                        Integer.parseInt(
                                (String) fields.get("attempts")
                        )
                )
        );
    }

    public OtpVerificationResult verify(
            OtpPurpose purpose,
            String email,
            String challengeId,
            String submittedOtpHash,
            String registrationTokenHash,
            String emailIdentifier
    ) {

        List<String> keys = List.of(
                otpRedisKeys.challenge(purpose, email),
                otpRedisKeys.verificationRateLimit(purpose, email),
                otpRedisKeys.registrationToken(registrationTokenHash)
        );

        Long result = redisTemplate.execute(
                verifyOtpScript,
                keys,
                challengeId,
                submittedOtpHash,
                String.valueOf(
                        properties.maxAttempts()
                ),
                String.valueOf(
                        properties.maxVerificationAttemptsPerWindow()
                ),
                String.valueOf(
                        properties.rateLimitWindow().toSeconds()
                ),
                String.valueOf(
                        properties.registrationTokenExpiration().toSeconds()
                ),
                emailIdentifier
        );

        if (result == null) {
            throw new IllegalStateException(
                    "OTP verification script returned no result"
            );
        }

        return OtpVerificationResult.fromCode(result);
    }

    public boolean isRegistrationTokenValid(
            String tokenHash,
            String emailIdentifier
    ) {
        String key = otpRedisKeys.registrationToken(tokenHash);

        String storedEmailIdentifier =
                redisTemplate.opsForValue().get(key);

        return emailIdentifier.equals(storedEmailIdentifier);
    }

    public boolean consumeRegistrationToken(
            String tokenHash,
            String emailIdentifier
    ) {
        List<String> keys = List.of(
                otpRedisKeys.registrationToken(tokenHash)
        );

        Long result = redisTemplate.execute(
                consumeRegistrationTokenScript,
                keys,
                emailIdentifier
        );

        if (result == null) {
            throw new IllegalStateException(
                    "Registration token consumption returned no result"
            );
        }

        return result == 1L;
    }

    private void validateDuration(
            Duration duration,
            String propertyName
    ) {

        if (duration == null
                || duration.toSeconds() <= 0
                || duration.getNano() != 0) {

            throw new IllegalArgumentException(
                    propertyName
                            + " must be a positive whole-second duration"
            );
        }
    }


}