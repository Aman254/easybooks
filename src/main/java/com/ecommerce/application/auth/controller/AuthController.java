package com.ecommerce.application.auth.controller;

import com.ecommerce.application.auth.dto.request.RegisterRequest;
import com.ecommerce.application.auth.dto.request.SendOtpRequest;
import com.ecommerce.application.auth.dto.request.VerifyOtpRequest;
import com.ecommerce.application.auth.dto.response.RegisterResponse;
import com.ecommerce.application.auth.dto.response.SendOtpResponse;
import com.ecommerce.application.auth.dto.response.VerifyOtpResponse;
import com.ecommerce.application.auth.service.AuthService;
import com.ecommerce.application.auth.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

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
}
