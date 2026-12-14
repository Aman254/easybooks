package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.LoginRequest;
import com.ecommerce.application.auth.session.LoginResult;
import com.ecommerce.application.auth.session.VerifiedCredentials;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final CredentialAuthenticationService
            credentialAuthenticationService;

    private final SessionService sessionService;

    public LoginResult login(LoginRequest request) {

        VerifiedCredentials verifiedCredentials =
                credentialAuthenticationService.authenticate(
                        request
                );

        return sessionService.createSession(
                verifiedCredentials
        );
    }
}