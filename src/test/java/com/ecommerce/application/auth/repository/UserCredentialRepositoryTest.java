package com.ecommerce.application.auth.repository;

import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
 class UserCredentialRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserCredentialRepository userCredentialRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveCredentialWithSharedPrimaryKey() {

        // Arrange
        User user = new User(
                "Aman",
                "Mishra",
                "credential@example.com"
        );

        User savedUser = userRepository.saveAndFlush(user);

        String passwordHash = "dummy-password-hash";

        UserCredential credential = new UserCredential(
                savedUser,
                passwordHash
        );

        // Act
        userCredentialRepository.saveAndFlush(credential);

        entityManager.clear();

        UserCredential retrievedCredential =
                userCredentialRepository
                        .findById(savedUser.getId())
                        .orElseThrow();

        // Assert
        assertThat(retrievedCredential.getUserId())
                .isEqualTo(savedUser.getId());

        assertThat(retrievedCredential.getUser().getId())
                .isEqualTo(savedUser.getId());

        assertThat(retrievedCredential.getPasswordHash())
                .isEqualTo(passwordHash);

        assertThat(retrievedCredential.getCreatedAt())
                .isNotNull();

        assertThat(retrievedCredential.getPasswordChangedAt())
                .isNotNull();
    }
}
