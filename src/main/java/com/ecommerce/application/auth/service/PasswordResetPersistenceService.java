package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.otp.OtpRedisRepository;
import com.ecommerce.application.auth.otp.PasswordResetIdentifier;
import com.ecommerce.application.auth.repository.AuthSessionRepository;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.enums.UserStatus;
import com.ecommerce.application.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetPersistenceService {

    private final UserRepository userRepository;

    private final UserCredentialRepository userCredentialRepository;

    private final AuthSessionRepository authSessionRepository;

    private final OtpRedisRepository otpRedisRepository;

    private final PasswordResetIdentifier passwordResetIdentifier;

    @Transactional
    public void resetPassword(
            UUID userId,
            String normalizedEmail,
            String tokenHash,
            String newPasswordHash
    ) {

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(this::invalidResetToken);

        if (!user.getEmail().equals(normalizedEmail)
                || user.getStatus() != UserStatus.ACTIVE
                || !user.isEmailVerified()) {

            throw invalidResetToken();
        }

        UserCredential credential =
                userCredentialRepository.findById(userId)
                        .orElseThrow(this::invalidResetToken);

        String credentialIdentifier =
                passwordResetIdentifier.generate(
                        normalizedEmail,
                        credential
                );

        boolean consumed =
                otpRedisRepository.consumePasswordResetToken(
                        tokenHash,
                        credentialIdentifier
                );

        if (!consumed) {
            throw invalidResetToken();
        }

        credential.changePassword(newPasswordHash);

        authSessionRepository.findByUser_Id(userId)
                .ifPresent(authSessionRepository::delete);
    }

    private BusinessException invalidResetToken() {

        return new BusinessException(
                ErrorCode.INVALID_PASSWORD_RESET_TOKEN
        );
    }
}