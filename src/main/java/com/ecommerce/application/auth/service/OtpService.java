package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.config.OtpProperties;
import com.ecommerce.application.auth.dto.response.SendOtpResponse;
import com.ecommerce.application.auth.otp.*;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.email.service.EmailService;
import com.ecommerce.application.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpProperties properties;

    private final OtpGenerator otpGenerator;

    private final OtpHasher otpHasher;

    private final OtpRedisRepository otpRedisRepository;

    private final OtpEmailTemplate otpEmailTemplate;

    private final EmailService emailService;

    private final UserRepository userRepository;

    public SendOtpResponse sendRegistrationOtp(String email, String ipAddress) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        OtpPurpose purpose = OtpPurpose.REGISTER;

        String challengeId = UUID.randomUUID().toString();

        String otp = otpGenerator.generate();

        String otpHash = otpHasher.hash(
                purpose,
                normalizedEmail,
                challengeId,
                otp
        );

        OtpIssueResult result = otpRedisRepository.issue(
                purpose,
                normalizedEmail,
                ipAddress,
                challengeId,
                otpHash
        );

        handleIssueResult(result);

        if (!userRepository.existsByEmail(normalizedEmail)) {
            emailService.sendEmail(
                    normalizedEmail,
                    "EasyBooks - Verify your email",
                    otpEmailTemplate.registration(
                            otp,
                            properties.expiration().toMinutes()
                    )
            );
        }
        return new SendOtpResponse(
                "If the email is eligible, a verification code will be sent",
                properties.expiration().toSeconds(),
                properties.resendCooldown().toSeconds()
        );
    }

    private void handleIssueResult(OtpIssueResult result) {

        switch (result) {
            case SUCCESS -> {
                // Continue with email delivery
            }

            case COOLDOWN_ACTIVE -> throw new BusinessException(
                    ErrorCode.OTP_RESEND_COOLDOWN
            );

            case EMAIL_RATE_LIMIT_EXCEEDED -> throw new BusinessException(
                    ErrorCode.OTP_EMAIL_RATE_LIMIT_EXCEEDED
            );

            case IP_RATE_LIMIT_EXCEEDED -> throw new BusinessException(
                    ErrorCode.OTP_IP_RATE_LIMIT_EXCEEDED
            );
        }
    }


}
