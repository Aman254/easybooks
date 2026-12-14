package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.otp.OtpHasher;
import com.ecommerce.application.auth.otp.OtpRedisRepository;
import com.ecommerce.application.auth.otp.RegistrationTokenHasher;
import com.ecommerce.application.common.exception.BusinessException;
import com.ecommerce.application.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegistrationTokenService {

    private final RegistrationTokenHasher registrationTokenHasher;
    private final OtpHasher otpHasher;
    private final OtpRedisRepository otpRedisRepository;

    public void validate(
            String registrationToken,
            String normalizedEmail
    ) {

        String tokenHash =
                registrationTokenHasher.hash(registrationToken);

        String emailIdentifier =
                otpHasher.hashEmail(normalizedEmail);

        boolean valid =
                otpRedisRepository.isRegistrationTokenValid(
                        tokenHash,
                        emailIdentifier
                );

        if (!valid) {
            throw new BusinessException(
                    ErrorCode.INVALID_REGISTRATION_TOKEN
            );
        }
    }

    public void consume(
            String registrationToken,
            String normalizedEmail
    ) {

        String tokenHash =
                registrationTokenHasher.hash(registrationToken);

        String emailIdentifier =
                otpHasher.hashEmail(normalizedEmail);

        boolean consumed =
                otpRedisRepository.consumeRegistrationToken(
                        tokenHash,
                        emailIdentifier
                );

        if (!consumed) {
            throw new BusinessException(
                    ErrorCode.INVALID_REGISTRATION_TOKEN
            );
        }
    }
}