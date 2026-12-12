package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.user.repository.UserRepository;
import org.springframework.dao.InvalidDataAccessApiUsageException;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class AuthServiceTransactionTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoSpyBean
    private UserCredentialRepository userCredentialRepository;

    @Test
    void shouldRollbackUserWhenCredentialPersistenceFails() {

        String email = "rollback-" + UUID.randomUUID()
                + "@example.com";

        RegisterRequest request = new RegisterRequest(
                "Aman",
                "Mishra",
                email,
                "MySecurePassword123"
        );

        doAnswer(invocation -> {

            entityManager.flush();

            throw new IllegalStateException(
                    "Simulated credential persistence failure"
            );

        }).when(userCredentialRepository)
                .save(any(UserCredential.class));

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(InvalidDataAccessApiUsageException.class)
                .hasRootCauseInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Simulated credential persistence failure");

        assertThat(userRepository.existsByEmail(email))
                .isFalse();
    }
}