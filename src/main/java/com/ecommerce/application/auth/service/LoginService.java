package com.ecommerce.application.auth.service;

import com.ecommerce.application.auth.dto.request.LoginRequest;
import com.ecommerce.application.auth.dto.response.AuthenticatedUser;
import com.ecommerce.application.auth.dto.response.LoginResponse;
import com.ecommerce.application.auth.jwt.JwtService;
import com.ecommerce.application.auth.session.CreatedSession;
import com.ecommerce.application.auth.session.LoginResult;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final CredentialAuthenticationService
            credentialAuthenticationService;

    private final JwtService jwtService;

    private final SessionService sessionService;

    public LoginResult login(LoginRequest request) {

        AuthenticatedUser user =
                credentialAuthenticationService.authenticate(request);

        CreatedSession session =
                sessionService.createSession(user.id());

        String accessToken =
                jwtService.generateAccessToken(
                        user,
                        session.sessionId()
                );

        LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessTokenExpirationInSeconds(),
                user
        );

        return new LoginResult(
                response,
                session.refreshToken(),
                session.expiresAt()
        );
    }
}