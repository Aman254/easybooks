package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.auth.dto.response.RegisterResponse;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RegistrationPersistenceService registrationPersistenceService;
    private final PasswordEncoder passwordEncoder;
    private final RegistrationTokenService registrationTokenService;

    public RegisterResponse register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 1. Validate registration token
        registrationTokenService.validate(
                request.registrationToken(),
                email
        );

        // 2. Check whether account already exists
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(
                    ErrorCode.EMAIL_ALREADY_EXISTS
            );
        }

        // 3. Hash password outside database transaction
        String passwordHash =
                passwordEncoder.encode(request.password());

        // 4. Prepare verified user
        User user = new User(
                request.firstName().trim(),
                request.lastName() == null
                        ? null
                        : request.lastName().trim(),
                email
        );

        user.setEmailVerified(true);

        // 5. Atomically consume registration token
        registrationTokenService.consume(
                request.registrationToken(),
                email
        );

        // 6. Persist user and credentials transactionally
        User savedUser;

        try {

            savedUser =
                    registrationPersistenceService.createUser(
                            user,
                            passwordHash
                    );

        } catch (DataIntegrityViolationException exception) {

            if (isDuplicateEmailViolation(exception)) {
                throw new BusinessException(
                        ErrorCode.EMAIL_ALREADY_EXISTS
                );
            }

            throw exception;
        }

        // 7. Return registration response
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.isEmailVerified()
        );
    }

    private boolean isDuplicateEmailViolation(
            Throwable exception
    ) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof
                    org.hibernate.exception.ConstraintViolationException violation) {

                if ("uq_users_email".equals(
                        violation.getConstraintName()
                )) {
                    return true;
                }
            }

            cause = cause.getCause();
        }

        return false;
    }
}