package com.emilai.backend.security;

import com.emilai.backend.model.User;
import com.emilai.backend.repository.UserRepository;
import com.emilai.backend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
@Transactional
public class EmailVerificationService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final RateLimitingService rateLimitingService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Autowired
    public EmailVerificationService(UserRepository userRepository, 
                                   EmailService emailService,
                                   RateLimitingService rateLimitingService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.rateLimitingService = rateLimitingService;
    }

    public boolean sendVerificationEmail(String email) {
        // Check rate limiting
        if (!rateLimitingService.isEmailVerificationAllowed(email)) {
            return false;
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);
        
        if (user == null) {
            // Don't reveal if user exists or not
            return true; // Return true to prevent email enumeration
        }

        if (user.getEmailVerified()) {
            return true; // Already verified
        }

        // Generate secure verification token
        String verificationToken = generateSecureToken();
        LocalDateTime expirationTime = LocalDateTime.now().plusHours(24);

        // Update user with new token
        user.setEmailVerificationToken(verificationToken);
        user.setEmailVerificationExpires(expirationTime);
        userRepository.save(user);

        // Send verification email
        try {
            emailService.sendEmailVerification(email, verificationToken);
            rateLimitingService.recordEmailVerificationAttempt(email, true);
            return true;
        } catch (Exception e) {
            rateLimitingService.recordEmailVerificationAttempt(email, false);
            return false;
        }
    }

    public boolean verifyEmail(String token) {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }

        User user = userRepository.findByEmailVerificationToken(token)
                .orElse(null);

        if (user == null) {
            return false;
        }

        // Check if token has expired
        if (user.getEmailVerificationExpires() == null || 
            user.getEmailVerificationExpires().isBefore(LocalDateTime.now())) {
            return false;
        }

        // Check if already verified
        if (user.getEmailVerified()) {
            return true;
        }

        // Verify the email
        user.setEmailVerified(true);
        user.setEmailVerificationToken(null);
        user.setEmailVerificationExpires(null);
        userRepository.save(user);

        return true;
    }

    public boolean resendVerificationEmail(String email) {
        // Check rate limiting
        if (!rateLimitingService.isEmailVerificationAllowed(email)) {
            return false;
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user == null) {
            return true; // Don't reveal if user exists
        }

        if (user.getEmailVerified()) {
            return true; // Already verified
        }

        // Generate new token
        String newToken = generateSecureToken();
        LocalDateTime expirationTime = LocalDateTime.now().plusHours(24);

        user.setEmailVerificationToken(newToken);
        user.setEmailVerificationExpires(expirationTime);
        userRepository.save(user);

        try {
            emailService.sendEmailVerification(email, newToken);
            rateLimitingService.recordEmailVerificationAttempt(email, true);
            return true;
        } catch (Exception e) {
            rateLimitingService.recordEmailVerificationAttempt(email, false);
            return false;
        }
    }

    public boolean isEmailVerified(String email) {
        User user = userRepository.findByEmail(email)
                .orElse(null);
        
        return user != null && user.getEmailVerified();
    }

    public int getRemainingVerificationAttempts(String email) {
        return rateLimitingService.getRemainingAttempts(email, "email_verification");
    }

    public LocalDateTime getNextAllowedVerificationTime(String email) {
        return rateLimitingService.getNextAllowedTime(email, "email_verification");
    }

    private String generateSecureToken() {
        // Generate 32 random bytes
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        
        // Encode to base64 URL-safe string
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    public void cleanupExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        userRepository.findByEmailVerificationExpiresBefore(now)
                .forEach(user -> {
                    user.setEmailVerificationToken(null);
                    user.setEmailVerificationExpires(null);
                    userRepository.save(user);
                });
    }
}
