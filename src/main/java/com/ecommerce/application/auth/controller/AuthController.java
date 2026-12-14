package com.ecommerce.application.auth.controller;

import com.ecommerce.application.auth.dto.request.LoginRequest;
import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.auth.dto.request.SendOtpRequest;
import com.ecommerce.application.auth.dto.request.VerifyOtpRequest;
import com.ecommerce.application.auth.dto.response.*;
import com.ecommerce.application.auth.service.AuthService;
import com.ecommerce.application.auth.service.CurrentUserService;
import com.ecommerce.application.auth.service.LoginService;
import com.ecommerce.application.auth.service.OtpService;
import com.ecommerce.application.auth.session.LoginResult;
import com.ecommerce.application.auth.session.RefreshTokenCookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.ecommerce.application.auth.service.RefreshService;
import org.springframework.web.bind.annotation.CookieValue;
import com.ecommerce.application.auth.service.LogoutService;
import com.ecommerce.application.auth.dto.request.ResetPasswordRequest;
import com.ecommerce.application.auth.dto.response.VerifyPasswordResetOtpResponse;
import com.ecommerce.application.auth.service.PasswordResetService;
import com.ecommerce.application.auth.dto.request.ChangePasswordRequest;
import com.ecommerce.application.auth.service.ChangePasswordService;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;
    private final LoginService loginService;
    private final CurrentUserService currentUserService;
    private final RefreshTokenCookieService refreshTokenCookieService;
    private final RefreshService refreshService;
    private final LogoutService logoutService;
    private final PasswordResetService passwordResetService;
    private final ChangePasswordService changePasswordService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/register/send-otp")
    public ResponseEntity<SendOtpResponse> sendRegistrationOtp(
            @Valid @RequestBody SendOtpRequest request,
            HttpServletRequest servletRequest
    ) {
        SendOtpResponse response = otpService.sendRegistrationOtp(
                request.email(),
                servletRequest.getRemoteAddr()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register/verify-otp")
    public ResponseEntity<VerifyOtpResponse> verifyRegistrationOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {

        VerifyOtpResponse response =
                otpService.verifyRegistrationOtp(
                        request.email(),
                        request.otp()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        LoginResult result = loginService.login(request);

        ResponseCookie refreshCookie =
                refreshTokenCookieService.createCookie(
                        result.refreshToken(),
                        result.refreshTokenExpiresAt()
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshCookie.toString()
                )
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store"
                )
                .body(result.response());
    }

    @GetMapping("/me")
    public ResponseEntity<AuthenticatedUser> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(currentUserService.getCurrentUser(userId));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(

            @CookieValue(
                    name = RefreshTokenCookieService.COOKIE_NAME,
                    required = false
            )
            String refreshToken

    ) {

        LoginResult result =
                refreshService.refresh(refreshToken);

        ResponseCookie refreshCookie =
                refreshTokenCookieService.createCookie(
                        result.refreshToken(),
                        result.refreshTokenExpiresAt()
                );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshCookie.toString()
                )
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store"
                )
                .body(result.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(

            @CookieValue(
                    name = RefreshTokenCookieService.COOKIE_NAME,
                    required = false
            )
            String refreshToken

    ) {

        logoutService.logout(refreshToken);

        ResponseCookie clearedCookie =
                refreshTokenCookieService.clearCookie();

        return ResponseEntity.noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        clearedCookie.toString()
                )
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store"
                )
                .build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<SendOtpResponse> forgotPassword(
            @Valid @RequestBody SendOtpRequest request,
            HttpServletRequest servletRequest
    ) {

        SendOtpResponse response =
                otpService.sendPasswordResetOtp(
                        request.email(),
                        servletRequest.getRemoteAddr()
                );

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(response);
    }

    @PostMapping("/forgot-password/verify-otp")
    public ResponseEntity<VerifyPasswordResetOtpResponse> verifyPasswordResetOtp(
            @Valid @RequestBody VerifyOtpRequest request
    ) {

        VerifyPasswordResetOtpResponse response =
                otpService.verifyPasswordResetOtp(
                        request.email(),
                        request.otp()
                );

        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {

        passwordResetService.resetPassword(request);

        return ResponseEntity.noContent()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChangePasswordRequest request
    ) {

        UUID userId = UUID.fromString(jwt.getSubject());

        UUID sessionId = UUID.fromString(
                jwt.getClaimAsString("sid")
        );

        changePasswordService.changePassword(
                userId,
                sessionId,
                request
        );

        ResponseCookie refreshCookie =
                refreshTokenCookieService.clearCookie();

        return ResponseEntity.noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        refreshCookie.toString()
                )
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .build();
    }

}
