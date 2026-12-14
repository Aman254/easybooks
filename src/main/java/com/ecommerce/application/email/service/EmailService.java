package com.ecommerce.application.email.service;

public interface EmailService {
    void sendEmail(String to, String subject, String html);
}
