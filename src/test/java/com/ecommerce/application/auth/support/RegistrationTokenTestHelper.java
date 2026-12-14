package com.ecommerce.application.auth.support;

import com.ecommerce.application.auth.config.OtpProperties;
import com.ecommerce.application.auth.otp.OtpHasher;
import com.ecommerce.application.auth.otp.OtpRedisKeys;
import com.ecommerce.application.auth.otp.RegistrationTokenGenerator;
import com.ecommerce.application.auth.otp.RegistrationTokenHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Locale;

@TestComponent
@RequiredArgsConstructor
public class RegistrationTokenTestHelper {

    private final RegistrationTokenGenerator registrationTokenGenerator;
    private final RegistrationTokenHasher registrationTokenHasher;
    private final OtpHasher otpHasher;
    private final OtpRedisKeys otpRedisKeys;
    private final OtpProperties properties;
    private final StringRedisTemplate redisTemplate;

    public String createValidToken(String email) {

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        String token = registrationTokenGenerator.generate();

        String tokenHash = registrationTokenHasher.hash(token);

        String emailIdentifier =
                otpHasher.hashEmail(normalizedEmail);

        String key = otpRedisKeys.registrationToken(tokenHash);

        redisTemplate.opsForValue().set(
                key,
                emailIdentifier,
                properties.registrationTokenExpiration()
        );

        return token;
    }

    public boolean exists(String token) {

        String tokenHash = registrationTokenHasher.hash(token);

        String key = otpRedisKeys.registrationToken(tokenHash);

        return Boolean.TRUE.equals(
                redisTemplate.hasKey(key)
        );
    }

    public void delete(String token) {

        String tokenHash = registrationTokenHasher.hash(token);

        String key = otpRedisKeys.registrationToken(tokenHash);

        redisTemplate.delete(key);
    }
}