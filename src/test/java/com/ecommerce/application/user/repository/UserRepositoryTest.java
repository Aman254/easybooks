package com.ecommerce.application.user.repository;

import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.enums.Role;
import com.ecommerce.application.user.enums.UserStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataIntegrityViolationException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveUser() {

        // Arrange
        User user = new User(
                "Aman",
                "Mishra",
                "aman@example.com"
        );

        // Act
        User savedUser = userRepository.saveAndFlush(user);

        entityManager.clear();

        User retrievedUser = userRepository
                .findById(savedUser.getId())
                .orElseThrow();

        // Assert
        assertThat(retrievedUser.getId()).isNotNull();
        assertThat(retrievedUser.getFirstName()).isEqualTo("Aman");
        assertThat(retrievedUser.getLastName()).isEqualTo("Mishra");
        assertThat(retrievedUser.getEmail()).isEqualTo("aman@example.com");
        assertThat(retrievedUser.getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(retrievedUser.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(retrievedUser.isEmailVerified()).isFalse();
        assertThat(retrievedUser.getCreatedAt()).isNotNull();
        assertThat(retrievedUser.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldRejectDuplicateEmail() {

        User firstUser = new User(
                "Aman",
                "Mishra",
                "duplicate@example.com"
        );

        User secondUser = new User(
                "Rahul",
                "Sharma",
                "duplicate@example.com"
        );

        userRepository.saveAndFlush(firstUser);

        assertThatThrownBy(() ->
                userRepository.saveAndFlush(secondUser)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}
