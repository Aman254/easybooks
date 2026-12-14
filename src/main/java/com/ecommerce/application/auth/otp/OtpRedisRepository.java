package com.ecommerce.application.auth.otp;

import com.ecommerce.application.auth.config.OtpProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.List;

@Repository
public class OtpRedisRepository {

    private final StringRedisTemplate redisTemplate;

    private final OtpRedisKeys otpRedisKeys;

    private final OtpProperties properties;

    private final DefaultRedisScript<Long> issueOtpScript;

    public OtpRedisRepository(
            StringRedisTemplate redisTemplate,
            OtpRedisKeys otpRedisKeys,
            OtpProperties properties,
            @Qualifier("issueOtpScript")
            DefaultRedisScript<Long> issueOtpScript
    ) {
        this.redisTemplate = redisTemplate;
        this.otpRedisKeys = otpRedisKeys;
        this.properties = properties;
        this.issueOtpScript = issueOtpScript;

        validateDuration(properties.expiration());
        validateDuration(properties.resendCooldown());
        validateDuration(properties.rateLimitWindow());
        validateDuration(properties.registrationTokenExpiration());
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
                    "Redis returned an empty OTP issue result"
            );
        }

        return OtpIssueResult.fromCode(result);
    }

    private void validateDuration(Duration duration) {

        if (duration == null
                || duration.toSeconds() <= 0
                || duration.getNano() != 0) {

            throw new IllegalStateException(
                    "OTP durations must be positive whole seconds"
            );
        }
    }
}