package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.UUID;

import static org.mockito.Mockito.doReturn;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class AuthServiceDuplicateEmailTest {

    @Autowired
    private AuthService authService;

    @MockitoSpyBean
    private UserRepository userRepository;

    @Test
    void shouldHandleDatabaseDuplicateEmailViolation() {

        String email = "duplicate-" + UUID.randomUUID()
                + "@example.com";

        User existingUser = userRepository.saveAndFlush(
                new User("Aman", "Mishra", email)
        );

        try {

            doReturn(false)
                    .when(userRepository)
                    .existsByEmail(email);

            RegisterRequest request = new RegisterRequest(
                    "Rahul",
                    "Sharma",
                    email,
                    "MySecurePassword123"
            );

            assertThatThrownBy(() -> authService.register(request))
                    .isInstanceOfSatisfying(
                            BusinessException.class,
                            exception -> assertThat(
                                    exception.getErrorCode()
                            ).isEqualTo(
                                    ErrorCode.EMAIL_ALREADY_EXISTS
                            )
                    );

            assertThat(userRepository.findByEmail(email))
                    .isPresent()
                    .get()
                    .extracting(User::getId)
                    .isEqualTo(existingUser.getId());

        } finally {
            userRepository.deleteById(existingUser.getId());
        }
    }
}