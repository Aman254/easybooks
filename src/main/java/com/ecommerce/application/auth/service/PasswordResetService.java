package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.ResetPasswordRequest;
import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.otp.OtpRedisRepository;
import com.ecommerce.application.auth.otp.PasswordResetIdentifier;
import com.ecommerce.application.auth.otp.RegistrationTokenHasher;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.enums.UserStatus;
import com.ecommerce.application.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final UserRepository userRepository;

    private final UserCredentialRepository userCredentialRepository;

    private final RegistrationTokenHasher registrationTokenHasher;

    private final PasswordResetIdentifier passwordResetIdentifier;

    private final OtpRedisRepository otpRedisRepository;

    private final PasswordEncoder passwordEncoder;

    private final PasswordResetPersistenceService
            passwordResetPersistenceService;

    public void resetPassword(ResetPasswordRequest request) {

        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String tokenHash = registrationTokenHasher.hash(
                request.passwordResetToken()
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .filter(value ->
                        value.getStatus() == UserStatus.ACTIVE
                )
                .filter(User::isEmailVerified)
                .orElseThrow(this::invalidResetToken);

        UserCredential credential =
                userCredentialRepository.findById(user.getId())
                        .orElseThrow(this::invalidResetToken);

        String credentialIdentifier =
                passwordResetIdentifier.generate(
                        normalizedEmail,
                        credential
                );

        boolean valid =
                otpRedisRepository.isPasswordResetTokenValid(
                        tokenHash,
                        credentialIdentifier
                );

        if (!valid) {
            throw invalidResetToken();
        }

        String newPasswordHash = passwordEncoder.encode(
                request.newPassword()
        );

        passwordResetPersistenceService.resetPassword(
                user.getId(),
                normalizedEmail,
                tokenHash,
                newPasswordHash
        );
    }

    private BusinessException invalidResetToken() {

        return new BusinessException(
                ErrorCode.INVALID_PASSWORD_RESET_TOKEN
        );
    }
}