package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.LoginRequest;
import com.ecommerce.application.auth.dto.response.AuthenticatedUser;
import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.enums.UserStatus;
import com.ecommerce.application.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.UUID;

@Service
public class CredentialAuthenticationService {

    private final UserRepository userRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final PasswordEncoder passwordEncoder;

    private final String dummyPasswordHash;

    public CredentialAuthenticationService(
            UserRepository userRepository,
            UserCredentialRepository userCredentialRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.userCredentialRepository = userCredentialRepository;
        this.passwordEncoder = passwordEncoder;

        this.dummyPasswordHash = passwordEncoder.encode(
                UUID.randomUUID().toString()
        );
    }

    public AuthenticatedUser authenticate(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElse(null);

        UserCredential credential = user == null
                ? null
                : userCredentialRepository.findById(user.getId())
                .orElse(null);

        String passwordHash = credential == null
                ? dummyPasswordHash
                : credential.getPasswordHash();

        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                passwordHash
        );

        if (user == null
                || credential == null
                || !passwordMatches) {

            throw new BusinessException(
                    ErrorCode.INVALID_CREDENTIALS
            );
        }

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

        return new AuthenticatedUser(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.isEmailVerified()
        );
    }
}