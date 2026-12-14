package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.auth.dto.response.RegisterResponse;
import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.auth.support.RegistrationTokenTestHelper;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.enums.Role;
import com.ecommerce.application.user.enums.UserStatus;
import com.ecommerce.application.user.repository.UserRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Import(RegistrationTokenTestHelper.class)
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

    @Autowired
    private RegistrationTokenTestHelper tokenTestHelper;

    private final List<String> generatedTokens =
            new ArrayList<>();

    private String createToken(String email) {

        String token = tokenTestHelper.createValidToken(email);

        generatedTokens.add(token);

        return token;
    }

    @AfterEach
    void cleanupTokens() {

        generatedTokens.forEach(tokenTestHelper::delete);

        generatedTokens.clear();
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        String email = "aman-" + UUID.randomUUID()
                + "@example.com";

        String registrationToken = createToken(email);

        RegisterRequest request = new RegisterRequest(
                "Aman",
                "Mishra",
                email.toUpperCase(java.util.Locale.ROOT),
                "MySecurePassword123",
                registrationToken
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
        assertThat(response.email()).isEqualTo(email);
        assertThat(response.emailVerified()).isTrue();

        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(user.isEmailVerified()).isTrue();
        assertThat(user.getEmail()).isEqualTo(email);

        assertThat(credential.getUserId())
                .isEqualTo(user.getId());

        assertThat(credential.getPasswordHash())
                .isNotEqualTo(request.password())
                .startsWith("$argon2id$");

        assertThat(passwordEncoder.matches(
                request.password(),
                credential.getPasswordHash()
        )).isTrue();

        assertThat(tokenTestHelper.exists(registrationToken))
                .isFalse();
    }

    @Test
    void shouldRejectDuplicateEmail() {

        String email = "duplicate-" + UUID.randomUUID()
                + "@example.com";

        String firstToken = createToken(email);

        RegisterRequest firstRequest = new RegisterRequest(
                "Aman",
                "Mishra",
                email,
                "MySecurePassword123",
                firstToken
        );

        authService.register(firstRequest);

        String secondToken = createToken(email);

        RegisterRequest secondRequest = new RegisterRequest(
                "Rahul",
                "Sharma",
                email.toUpperCase(java.util.Locale.ROOT),
                "AnotherSecurePassword123",
                secondToken
        );

        assertThatThrownBy(() -> authService.register(secondRequest))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(ErrorCode.EMAIL_ALREADY_EXISTS)
                );
    }

    @Test
    void shouldRejectInvalidRegistrationToken() {

        String email = "invalid-" + UUID.randomUUID()
                + "@example.com";

        String invalidToken = "A".repeat(43);

        RegisterRequest request = new RegisterRequest(
                "Aman",
                "Mishra",
                email,
                "MySecurePassword123",
                invalidToken
        );

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(
                                        ErrorCode.INVALID_REGISTRATION_TOKEN
                                )
                );

        assertThat(userRepository.existsByEmail(email))
                .isFalse();
    }

    @Test
    void shouldRejectTokenBelongingToDifferentEmail() {

        String verifiedEmail = "verified-" + UUID.randomUUID()
                + "@example.com";

        String differentEmail = "different-" + UUID.randomUUID()
                + "@example.com";

        String registrationToken = createToken(verifiedEmail);

        RegisterRequest request = new RegisterRequest(
                "Aman",
                "Mishra",
                differentEmail,
                "MySecurePassword123",
                registrationToken
        );

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(
                                        ErrorCode.INVALID_REGISTRATION_TOKEN
                                )
                );

        assertThat(userRepository.existsByEmail(differentEmail))
                .isFalse();

        assertThat(tokenTestHelper.exists(registrationToken))
                .isTrue();
    }

    @Test
    void shouldRejectConsumedRegistrationToken() {

        String email = "replay-" + UUID.randomUUID()
                + "@example.com";

        String registrationToken = createToken(email);

        RegisterRequest request = new RegisterRequest(
                "Aman",
                "Mishra",
                email,
                "MySecurePassword123",
                registrationToken
        );

        authService.register(request);

        assertThat(tokenTestHelper.exists(registrationToken))
                .isFalse();

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOfSatisfying(
                        BusinessException.class,
                        exception -> assertThat(exception.getErrorCode())
                                .isEqualTo(
                                        ErrorCode.INVALID_REGISTRATION_TOKEN
                                )
                );
    }
}