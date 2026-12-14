package com.ecommerce.application.auth.otp;

import com.ecommerce.application.auth.entity.UserCredential;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PasswordResetIdentifier {

    private final RegistrationTokenHasher tokenHasher;

    public String generate(
            String normalizedEmail,
            UserCredential credential
    ) {

        return tokenHasher.hash(
                normalizedEmail
                        + ":"
                        + credential.getUserId()
                        + ":"
                        + credential.getPasswordHash()
        );
    }
}