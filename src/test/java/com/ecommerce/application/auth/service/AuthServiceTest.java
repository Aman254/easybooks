package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.auth.dto.response.RegisterResponse;
import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.enums.Role;
import com.ecommerce.application.user.enums.UserStatus;
import com.ecommerce.application.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserCredentialRepository userCredentialRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "Aman",
                "Mishra",
                "AMAN@example.com",
                "MySecurePassword123"
        );

        RegisterResponse response = authService.register(request);

        entityManager.flush();
        entityManager.clear();

        User user = userRepository.findById(response.id())
                .orElseThrow();

        UserCredential credential = userCredentialRepository
                .findById(response.id())
                .orElseThrow();

        assertThat(response.id()).isNotNull();
        assertThat(response.firstName()).isEqualTo("Aman");
        assertThat(response.lastName()).isEqualTo("Mishra");
        assertThat(response.email()).isEqualTo("aman@example.com");
        assertThat(response.emailVerified()).isFalse();

        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.isEmailVerified()).isFalse();
        assertThat(user.getEmail()).isEqualTo("aman@example.com");

        assertThat(credential.getUserId()).isEqualTo(user.getId());

        assertThat(credential.getPasswordHash())
                .isNotEqualTo(request.password())
                .startsWith("$argon2id$");

        assertThat(passwordEncoder.matches(
                request.password(),
                credential.getPasswordHash()
        )).isTrue();
    }

    @Test
    void shouldRejectDuplicateEmail() {

        RegisterRequest firstRequest = new RegisterRequest(
                "Aman",
                "Mishra",
                "duplicate@example.com",
                "MySecurePassword123"
        );

        authService.register(firstRequest);

        RegisterRequest secondRequest = new RegisterRequest(
                "Rahul",
                "Sharma",
                "DUPLICATE@example.com",
                "AnotherSecurePassword123"
        );

        assertThatThrownBy(() -> authService.register(secondRequest))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS)
                );
    }
}