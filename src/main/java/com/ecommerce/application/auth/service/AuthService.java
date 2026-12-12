package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.auth.dto.response.RegisterResponse;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RegistrationPersistenceService registrationPersistenceService;
    private final PasswordEncoder passwordEncoder;


    public RegisterResponse register(RegisterRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(
                    ErrorCode.EMAIL_ALREADY_EXISTS
            );
        }

        String passwordHash = passwordEncoder.encode(
                request.password()
        );

        User user = new User(
                request.firstName().trim(),
                request.lastName() == null
                        ? null
                        : request.lastName().trim(),
                email
        );

        User savedUser;

        try {
            savedUser = registrationPersistenceService.createUser(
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

        return new RegisterResponse(savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.isEmailVerified()
        );
    }

    private boolean isDuplicateEmailViolation(Throwable exception) {
        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {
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
