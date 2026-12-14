
package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.ChangePasswordRequest;
import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangePasswordService {

    private final UserCredentialRepository userCredentialRepository;

    private final PasswordEncoder passwordEncoder;

    private final ChangePasswordPersistenceService
            changePasswordPersistenceService;

    public void changePassword(
            UUID userId,
            UUID sessionId,
            ChangePasswordRequest request
    ) {

        UserCredential credential =
                userCredentialRepository.findById(userId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        ErrorCode.INVALID_CURRENT_PASSWORD
                                )
                        );

        String currentPasswordHash =
                credential.getPasswordHash();

        boolean passwordMatches = passwordEncoder.matches(
                request.currentPassword(),
                currentPasswordHash
        );

        if (!passwordMatches) {

            throw new BusinessException(
                    ErrorCode.INVALID_CURRENT_PASSWORD
            );
        }

        if (request.currentPassword()
                .equals(request.newPassword())) {

            throw new BusinessException(
                    ErrorCode.NEW_PASSWORD_SAME_AS_CURRENT
            );
        }

        String newPasswordHash = passwordEncoder.encode(
                request.newPassword()
        );

        changePasswordPersistenceService.changePassword(
                userId,
                sessionId,
                currentPasswordHash,
                newPasswordHash
        );
    }
}
