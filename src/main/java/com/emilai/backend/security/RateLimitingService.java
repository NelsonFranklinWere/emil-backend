package com.emilai.backend.security;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class RateLimitingService {

    // Rate limiting configurations
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final int MAX_REGISTRATION_ATTEMPTS = 3;
    private static final int MAX_EMAIL_VERIFICATION_ATTEMPTS = 3;
    private static final int MAX_PASSWORD_RESET_ATTEMPTS = 3;
    
    // Time windows (in minutes)
    private static final int LOGIN_WINDOW_MINUTES = 15;
    private static final int REGISTRATION_WINDOW_MINUTES = 60;
    private static final int EMAIL_VERIFICATION_WINDOW_MINUTES = 30;
    private static final int PASSWORD_RESET_WINDOW_MINUTES = 30;

    private final ConcurrentMap<String, AttemptTracker> attempts = new ConcurrentHashMap<>();

    public boolean isLoginAllowed(String identifier) {
        return isAllowed(identifier, MAX_LOGIN_ATTEMPTS, LOGIN_WINDOW_MINUTES);
    }

    public boolean isRegistrationAllowed(String identifier) {
        return isAllowed(identifier, MAX_REGISTRATION_ATTEMPTS, REGISTRATION_WINDOW_MINUTES);
    }

    public boolean isEmailVerificationAllowed(String identifier) {
        return isAllowed(identifier, MAX_EMAIL_VERIFICATION_ATTEMPTS, EMAIL_VERIFICATION_WINDOW_MINUTES);
    }

    public boolean isPasswordResetAllowed(String identifier) {
        return isAllowed(identifier, MAX_PASSWORD_RESET_ATTEMPTS, PASSWORD_RESET_WINDOW_MINUTES);
    }

    public void recordLoginAttempt(String identifier, boolean successful) {
        recordAttempt(identifier, successful);
    }

    public void recordRegistrationAttempt(String identifier, boolean successful) {
        recordAttempt(identifier, successful);
    }

    public void recordEmailVerificationAttempt(String identifier, boolean successful) {
        recordAttempt(identifier, successful);
    }

    public void recordPasswordResetAttempt(String identifier, boolean successful) {
        recordAttempt(identifier, successful);
    }

    public void clearAttempts(String identifier) {
        attempts.remove(identifier);
    }

    public int getRemainingAttempts(String identifier, String type) {
        AttemptTracker tracker = attempts.get(identifier);
        if (tracker == null) {
            switch (type) {
                case "login": return MAX_LOGIN_ATTEMPTS;
                case "registration": return MAX_REGISTRATION_ATTEMPTS;
                case "email_verification": return MAX_EMAIL_VERIFICATION_ATTEMPTS;
                case "password_reset": return MAX_PASSWORD_RESET_ATTEMPTS;
                default: return 0;
            }
        }
        
        int maxAttempts = getMaxAttempts(type);
        return Math.max(0, maxAttempts - tracker.getAttemptCount());
    }

    public LocalDateTime getNextAllowedTime(String identifier, String type) {
        AttemptTracker tracker = attempts.get(identifier);
        if (tracker == null) {
            return LocalDateTime.now();
        }
        
        int windowMinutes = getWindowMinutes(type);
        return tracker.getFirstAttemptTime().plusMinutes(windowMinutes);
    }

    private boolean isAllowed(String identifier, int maxAttempts, int windowMinutes) {
        AttemptTracker tracker = attempts.get(identifier);
        if (tracker == null) {
            return true;
        }

        // Check if window has expired
        if (tracker.getFirstAttemptTime().plusMinutes(windowMinutes).isBefore(LocalDateTime.now())) {
            attempts.remove(identifier);
            return true;
        }

        return tracker.getAttemptCount() < maxAttempts;
    }

    private void recordAttempt(String identifier, boolean successful) {
        attempts.compute(identifier, (key, tracker) -> {
            if (tracker == null) {
                tracker = new AttemptTracker();
            }
            tracker.recordAttempt(successful);
            return tracker;
        });
    }

    private int getMaxAttempts(String type) {
        switch (type) {
            case "login": return MAX_LOGIN_ATTEMPTS;
            case "registration": return MAX_REGISTRATION_ATTEMPTS;
            case "email_verification": return MAX_EMAIL_VERIFICATION_ATTEMPTS;
            case "password_reset": return MAX_PASSWORD_RESET_ATTEMPTS;
            default: return 0;
        }
    }

    private int getWindowMinutes(String type) {
        switch (type) {
            case "login": return LOGIN_WINDOW_MINUTES;
            case "registration": return REGISTRATION_WINDOW_MINUTES;
            case "email_verification": return EMAIL_VERIFICATION_WINDOW_MINUTES;
            case "password_reset": return PASSWORD_RESET_WINDOW_MINUTES;
            default: return 60;
        }
    }

    private static class AttemptTracker {
        private int attemptCount = 0;
        private LocalDateTime firstAttemptTime = LocalDateTime.now();
        private LocalDateTime lastAttemptTime = LocalDateTime.now();

        public void recordAttempt(boolean successful) {
            if (successful) {
                // Reset on successful attempt
                attemptCount = 0;
                firstAttemptTime = LocalDateTime.now();
            } else {
                attemptCount++;
                if (attemptCount == 1) {
                    firstAttemptTime = LocalDateTime.now();
                }
                lastAttemptTime = LocalDateTime.now();
            }
        }

        public int getAttemptCount() {
            return attemptCount;
        }

        public LocalDateTime getFirstAttemptTime() {
            return firstAttemptTime;
        }

        public LocalDateTime getLastAttemptTime() {
            return lastAttemptTime;
        }
    }
}
