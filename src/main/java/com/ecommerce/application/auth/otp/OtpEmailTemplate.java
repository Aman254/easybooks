package com.ecommerce.application.auth.otp;

import org.springframework.stereotype.Component;

@Component
public class OtpEmailTemplate {

    public String registration(String otp, long expiryMinutes) {

        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family:Arial,sans-serif;
                             background:#f5f7fb;
                             padding:24px;">
                
                    <div style="max-width:480px;
                                margin:auto;
                                background:#ffffff;
                                padding:32px;
                                border-radius:16px;">
                
                        <h2 style="color:#2563eb;">
                            EasyBooks
                        </h2>
                
                        <h3>Verify your email address</h3>
                
                        <p>
                            Use the verification code below
                            to create your EasyBooks account.
                        </p>
                
                        <div style="background:#eff6ff;
                                    padding:20px;
                                    text-align:center;
                                    font-size:32px;
                                    font-weight:bold;
                                    letter-spacing:8px;
                                    color:#1e3a8a;
                                    border-radius:12px;">
                            %s
                        </div>
                
                        <p>
                            This code expires in %d minutes.
                        </p>
                
                        <p>Never share this code with anyone.</p>
                
                        <p style="color:#64748b;font-size:13px;">
                            If you didn't request this code,
                            you can safely ignore this email.
                        </p>
                
                        <hr>
                
                        <p style="color:#64748b;font-size:12px;">
                            EasyBooks — Your next chapter awaits.
                        </p>
                
                    </div>
                </body>
                </html>
                """.formatted(otp, expiryMinutes);
    }

    public String passwordReset(
            String otp,
            long expiryMinutes
    ) {

        return """
                <html>
                    <body style="font-family: Arial, sans-serif;">
                
                        <h2>Reset your EasyBooks password</h2>
                
                        <p>
                            We received a request to reset
                            your password.
                        </p>
                
                        <p>Your verification code is:</p>
                
                        <h1 style="letter-spacing: 8px;">
                            %s
                        </h1>
                
                        <p>
                            This code expires in %d minutes.
                        </p>
                
                        <p>
                            If you did not request a password reset,
                            you can ignore this email.
                        </p>
                
                        <p>EasyBooks Team</p>
                
                    </body>
                </html>
                """.formatted(otp, expiryMinutes);
    }
}