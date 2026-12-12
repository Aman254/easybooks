package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.entity.UserCredential;
import com.ecommerce.application.auth.repository.UserCredentialRepository;
import com.ecommerce.application.user.entity.User;
import com.ecommerce.application.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RegistrationPersistenceService {
    private final UserRepository userRepository;
    private final UserCredentialRepository userCredentialRepository;

    @Transactional
    public User createUser(User user, String passwordHash) {
        User savedUser = userRepository.save(user);

        UserCredential credential = new UserCredential(
                savedUser,
                passwordHash
        );

        userCredentialRepository.save(credential);

        return savedUser;
    }
}
