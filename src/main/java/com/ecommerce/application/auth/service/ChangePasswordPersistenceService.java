
package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.entity.AuthSession;
import com.ecommerce.application.auth.entity.UserCredential;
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

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangePasswordPersistenceService {

    private final UserRepository userRepository;

    private final UserCredentialRepository userCredentialRepository;

    private final AuthSessionRepository authSessionRepository;

    @Transactional
    public void changePassword(
            UUID userId,
            UUID sessionId,
            String verifiedPasswordHash,
            String newPasswordHash
    ) {

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new BusinessException(
                                ErrorCode.UNAUTHENTICATED
                        )
                );

        if (user.getStatus() != UserStatus.ACTIVE) {

            throw new BusinessException(
                    ErrorCode.ACCOUNT_NOT_ACTIVE
            );
        }

        if (!user.isEmailVerified()) {

            throw new BusinessException(
                    ErrorCode.EMAIL_NOT_VERIFIED
            );
        }

        AuthSession session =
                authSessionRepository.findByUser_Id(userId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.UNAUTHENTICATED
                                )
                        );

        if (!session.getId().equals(sessionId)
                || session.isExpired(Instant.now())) {

            throw new BusinessException(
                    ErrorCode.UNAUTHENTICATED
            );
        }

        UserCredential credential =
                userCredentialRepository.findById(userId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.INVALID_CURRENT_PASSWORD
                                )
                        );

        if (!credential.getPasswordHash()
                .equals(verifiedPasswordHash)) {

            throw new BusinessException(
                    ErrorCode.INVALID_CURRENT_PASSWORD
            );
        }

        credential.changePassword(newPasswordHash);

        authSessionRepository.delete(session);
    }
}
