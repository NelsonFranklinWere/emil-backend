package com.emilai.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.email.from:noreply@emilai.com}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmailVerification(String to, String token) {
        String subject = "Verify your Emil AI account";
        String verificationUrl = frontendUrl + "/auth/verify-email?token=" + token;
        
        String body = String.format("""
            Welcome to Emil AI!
            
            Please click the link below to verify your email address:
            %s
            
            This link will expire in 24 hours.
            
            If you didn't create an account with Emil AI, please ignore this email.
            
            Best regards,
            The Emil AI Team
            """, verificationUrl);

        sendEmail(to, subject, body);
    }

    public void sendPasswordResetEmail(String to, String token) {
        String subject = "Reset your Emil AI password";
        String resetUrl = frontendUrl + "/auth/reset-password?token=" + token;
        
        String body = String.format("""
            You requested a password reset for your Emil AI account.
            
            Click the link below to reset your password:
            %s
            
            This link will expire in 1 hour.
            
            If you didn't request a password reset, please ignore this email.
            
            Best regards,
            The Emil AI Team
            """, resetUrl);

        sendEmail(to, subject, body);
    }

    public void sendCompanyVerificationEmail(String to, String companyName, String token) {
        String subject = "Verify your company domain for Emil AI";
        String verificationUrl = frontendUrl + "/auth/verify-company?token=" + token;
        
        String body = String.format("""
            Welcome %s to Emil AI!
            
            To complete your company registration, please verify your domain by clicking the link below:
            %s
            
            This verification ensures that only authorized users from your company can access your Emil AI account.
            
            This link will expire in 7 days.
            
            Best regards,
            The Emil AI Team
            """, companyName, verificationUrl);

        sendEmail(to, subject, body);
    }

    public void sendWelcomeEmail(String to, String firstName, String companyName) {
        String subject = "Welcome to Emil AI!";
        
        String body = String.format("""
            Hi %s,
            
            Welcome to Emil AI! Your account has been successfully created for %s.
            
            You can now:
            • Create and manage job postings
            • Screen candidates with AI
            • Schedule interviews
            • Generate reports and analytics
            
            Get started by logging in at: %s
            
            If you have any questions, feel free to contact our support team.
            
            Best regards,
            The Emil AI Team
            """, firstName, companyName, frontendUrl);

        sendEmail(to, subject, body);
    }

    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            
            mailSender.send(message);
        } catch (Exception e) {
            // Log the error but don't throw it to avoid breaking the registration flow
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
        }
    }
}
