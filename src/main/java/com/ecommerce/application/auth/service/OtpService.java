
package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.config.OtpProperties;
import com.ecommerce.application.auth.dto.response.SendOtpResponse;
import com.ecommerce.application.auth.dto.response.VerifyOtpResponse;
import com.ecommerce.application.auth.dto.response.VerifyPasswordResetOtpResponse;
import com.ecommerce.application.auth.otp.*;

import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;

import com.ecommerce.application.email.service.EmailService;

import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.user.enums.UserStatus;
import com.ecommerce.application.user.repository.UserRepository;
import com.ecommerce.application.auth.repository.UserCredentialRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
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

    private final UserCredentialRepository userCredentialRepository;

    private final RegistrationTokenGenerator registrationTokenGenerator;

    private final RegistrationTokenHasher registrationTokenHasher;

    private final PasswordResetIdentifier passwordResetIdentifier;

    public SendOtpResponse sendRegistrationOtp(
            String email,
            String ipAddress
    ) {

        return sendOtp(
                OtpPurpose.REGISTER,
                email,
                ipAddress
        );
    }

    public SendOtpResponse sendPasswordResetOtp(
            String email,
            String ipAddress
    ) {

        return sendOtp(
                OtpPurpose.PASSWORD_RESET,
                email,
                ipAddress
        );
    }

    private SendOtpResponse sendOtp(
            OtpPurpose purpose,
            String email,
            String ipAddress
    ) {

        String normalizedEmail = normalizeEmail(email);

        String challengeId = UUID.randomUUID().toString();

        String otp = otpGenerator.generate();

        Optional<UserCredential> credential =
                purpose == OtpPurpose.PASSWORD_RESET
                        ? findEligibleCredential(normalizedEmail)
                        : Optional.empty();

        String otpIdentifier = switch (purpose) {

            case REGISTER -> normalizedEmail;

            case PASSWORD_RESET -> credential
                    .map(value -> passwordResetIdentifier.generate(
                            normalizedEmail,
                            value
                    ))
                    .orElseGet(() -> UUID.randomUUID().toString());
        };

        String otpHash = otpHasher.hash(
                purpose,
                otpIdentifier,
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

        switch (purpose) {

            case REGISTER -> {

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
            }

            case PASSWORD_RESET -> {

                if (credential.isPresent()) {

                    emailService.sendEmail(
                            normalizedEmail,
                            "EasyBooks - Reset your password",
                            otpEmailTemplate.passwordReset(
                                    otp,
                                    properties.expiration().toMinutes()
                            )
                    );
                }
            }
        }

        return new SendOtpResponse(
                "If the email is eligible, a verification code will be sent",
                properties.expiration().toSeconds(),
                properties.resendCooldown().toSeconds()
        );
    }

    public VerifyOtpResponse verifyRegistrationOtp(
            String email,
            String otp
    ) {

        String normalizedEmail = normalizeEmail(email);

        String token = verifyOtp(
                OtpPurpose.REGISTER,
                normalizedEmail,
                otp,
                normalizedEmail,
                otpHasher.hashEmail(normalizedEmail)
        );

        return new VerifyOtpResponse(
                "Email verified successfully",
                token,
                properties.registrationTokenExpiration().toSeconds()
        );
    }

    public VerifyPasswordResetOtpResponse verifyPasswordResetOtp(
            String email,
            String otp
    ) {

        String normalizedEmail = normalizeEmail(email);

        String credentialIdentifier =
                findEligibleCredential(normalizedEmail)
                        .map(credential ->
                                passwordResetIdentifier.generate(
                                        normalizedEmail,
                                        credential
                                )
                        )
                        .orElseGet(() -> UUID.randomUUID().toString());

        String token = verifyOtp(
                OtpPurpose.PASSWORD_RESET,
                normalizedEmail,
                otp,
                credentialIdentifier,
                credentialIdentifier
        );

        return new VerifyPasswordResetOtpResponse(
                "OTP verified successfully",
                token,
                properties.passwordResetTokenExpiration().toSeconds()
        );
    }

    private String verifyOtp(
            OtpPurpose purpose,
            String normalizedEmail,
            String otp,
            String otpIdentifier,
            String tokenIdentifier
    ) {

        if (otp == null || otp.length() != properties.length()) {

            throw new BusinessException(
                    ErrorCode.OTP_INVALID_OR_EXPIRED
            );
        }

        String challengeId = otpRedisRepository
                .findChallenge(purpose, normalizedEmail)
                .map(OtpChallenge::challengeId)
                .orElse("");

        String submittedOtpHash = otpHasher.hash(
                purpose,
                otpIdentifier,
                challengeId,
                otp
        );

        String token =
                registrationTokenGenerator.generate();

        String tokenHash =
                registrationTokenHasher.hash(token);

        OtpVerificationResult result = otpRedisRepository.verify(
                purpose,
                normalizedEmail,
                challengeId,
                submittedOtpHash,
                tokenHash,
                tokenIdentifier
        );

        handleVerificationResult(result);

        return token;
    }

    private Optional<UserCredential> findEligibleCredential(
            String normalizedEmail
    ) {

        return userRepository.findByEmail(normalizedEmail)
                .filter(user ->
                        user.getStatus() == UserStatus.ACTIVE
                )
                .filter(user -> user.isEmailVerified())
                .flatMap(user ->
                        userCredentialRepository.findById(user.getId())
                );
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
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

    private void handleVerificationResult(
            OtpVerificationResult result
    ) {

        switch (result) {

            case SUCCESS -> {
                // OTP verified successfully
            }

            case EXPIRED, INVALID_OTP, CHALLENGE_CHANGED -> throw new BusinessException(
                    ErrorCode.OTP_INVALID_OR_EXPIRED
            );

            case MAX_ATTEMPTS_EXCEEDED -> throw new BusinessException(
                    ErrorCode.OTP_MAX_ATTEMPTS_EXCEEDED
            );

            case VERIFICATION_RATE_LIMIT_EXCEEDED -> throw new BusinessException(
                    ErrorCode.OTP_VERIFICATION_RATE_LIMIT_EXCEEDED
            );
        }
    }
}
