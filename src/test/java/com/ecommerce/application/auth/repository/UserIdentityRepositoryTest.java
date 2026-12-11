package com.ecommerce.application.auth.repository;

import com.ecommerce.application.auth.entity.UserIdentity;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
public class UserIdentityRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserIdentityRepository userIdentityRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveUserIdentities() {

        // Arrange
        User user = new User(
                "Aman",
                "Mishra",
                "identity@example.com"
        );

        User savedUser = userRepository.saveAndFlush(user);

        UserIdentity googleIdentity = new UserIdentity(
                savedUser,
                "GOOGLE",
                "google-subject-123"
        );

        UserIdentity appleIdentity = new UserIdentity(
                savedUser,
                "APPLE",
                "apple-subject-456"
        );

        // Act
        userIdentityRepository.saveAndFlush(googleIdentity);
        userIdentityRepository.saveAndFlush(appleIdentity);

        entityManager.clear();

        UserIdentity retrievedIdentity = userIdentityRepository
                .findByProviderAndProviderSubject(
                        "GOOGLE",
                        "google-subject-123"
                )
                .orElseThrow();

        List<UserIdentity> identities = userIdentityRepository
                .findAllByUser_Id(savedUser.getId());

        // Assert
        assertThat(retrievedIdentity.getId()).isNotNull();

        assertThat(retrievedIdentity.getId())
                .isNotEqualTo(savedUser.getId());

        assertThat(retrievedIdentity.getUser().getId())
                .isEqualTo(savedUser.getId());

        assertThat(retrievedIdentity.getProvider())
                .isEqualTo("GOOGLE");

        assertThat(retrievedIdentity.getProviderSubject())
                .isEqualTo("google-subject-123");

        assertThat(retrievedIdentity.getCreatedAt()).isNotNull();
        assertThat(retrievedIdentity.getUpdatedAt()).isNotNull();

        assertThat(identities).hasSize(2);

        assertThat(identities)
                .extracting(UserIdentity::getProvider)
                .containsExactlyInAnyOrder("GOOGLE", "APPLE");
    }
    @Test
    void shouldRejectDuplicateProviderIdentity() {

        User firstUser = userRepository.saveAndFlush(
                new User("Aman", "Mishra", "first@example.com")
        );

        User secondUser = userRepository.saveAndFlush(
                new User("Rahul", "Sharma", "second@example.com")
        );

        UserIdentity firstIdentity = new UserIdentity(
                firstUser,
                "GOOGLE",
                "same-google-subject"
        );

        UserIdentity secondIdentity = new UserIdentity(
                secondUser,
                "GOOGLE",
                "same-google-subject"
        );

        userIdentityRepository.saveAndFlush(firstIdentity);

        assertThatThrownBy(() ->
                userIdentityRepository.saveAndFlush(secondIdentity)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }
}
