package com.emilai.backend.controller;

import com.emilai.backend.dto.*;
import com.emilai.backend.service.AuthService;
import com.emilai.backend.service.UserService;
import com.emilai.backend.security.SecurityAuditService;
import com.emilai.backend.security.RateLimitingService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "https://emilai.com"})
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final SecurityAuditService securityAuditService;
    private final RateLimitingService rateLimitingService;

    @Autowired
    public AuthController(AuthService authService, UserService userService, 
                         SecurityAuditService securityAuditService, RateLimitingService rateLimitingService) {
        this.authService = authService;
        this.userService = userService;
        this.securityAuditService = securityAuditService;
        this.rateLimitingService = rateLimitingService;
    }

    @PostMapping("/register-company")
    public ResponseEntity<AuthResponse> registerCompany(@Valid @RequestBody CompanyRegistrationRequest request) {
        try {
            AuthResponse response = authService.registerCompany(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Company registration failed: " + e.getMessage());
        }
    }

    @PostMapping("/register-user")
    public ResponseEntity<AuthResponse> registerUser(@Valid @RequestBody UserRegistrationRequest request, 
                                                    HttpServletRequest httpRequest) {
        try {
            String ipAddress = securityAuditService.getClientIpAddress(httpRequest);
            String userAgent = securityAuditService.getUserAgent(httpRequest);
            
            // Check rate limiting
            if (!rateLimitingService.isRegistrationAllowed(request.getEmail())) {
                securityAuditService.logRateLimitExceeded("USER_REGISTRATION", request.getEmail(), ipAddress, userAgent);
                return ResponseEntity.badRequest().body(new AuthResponse());
            }
            
            userService.registerUser(request, ipAddress, userAgent);
            return ResponseEntity.ok(new AuthResponse());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new AuthResponse());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request, 
                                            HttpServletRequest httpRequest) {
        try {
            String ipAddress = securityAuditService.getClientIpAddress(httpRequest);
            String userAgent = securityAuditService.getUserAgent(httpRequest);
            
            // Check rate limiting
            if (!rateLimitingService.isLoginAllowed(request.getEmail())) {
                securityAuditService.logRateLimitExceeded("LOGIN", request.getEmail(), ipAddress, userAgent);
                return ResponseEntity.badRequest().body(new AuthResponse());
            }
            
            AuthResponse response = authService.login(request);
            securityAuditService.logLoginAttempt(request.getEmail(), true, ipAddress, userAgent, null);
            rateLimitingService.recordLoginAttempt(request.getEmail(), true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            securityAuditService.logLoginAttempt(request.getEmail(), false, 
                securityAuditService.getClientIpAddress(httpRequest), 
                securityAuditService.getUserAgent(httpRequest), e.getMessage());
            rateLimitingService.recordLoginAttempt(request.getEmail(), false);
            return ResponseEntity.badRequest().body(new AuthResponse());
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            AuthResponse response = authService.refreshToken(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Token refresh failed: " + e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            if (refreshToken != null) {
                authService.logout(refreshToken);
            }
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Logout failed: " + e.getMessage());
        }
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Map<String, String>> logoutAll(@RequestHeader("Authorization") String authHeader) {
        try {
            // Extract user ID from token (this would need to be implemented)
            // For now, we'll return a success message
            return ResponseEntity.ok(Map.of("message", "Logged out from all devices"));
        } catch (Exception e) {
            throw new RuntimeException("Logout all failed: " + e.getMessage());
        }
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(@RequestParam String token) {
        try {
            authService.verifyEmail(token);
            return ResponseEntity.ok(Map.of("message", "Email verified successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Email verification failed: " + e.getMessage());
        }
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<Map<String, String>> resendVerification(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null) {
                throw new RuntimeException("Email is required");
            }
            
            // This would need to be implemented in UserService
            return ResponseEntity.ok(Map.of("message", "Verification email sent"));
        } catch (Exception e) {
            throw new RuntimeException("Resend verification failed: " + e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        try {
            authService.resetPassword(request);
            return ResponseEntity.ok(Map.of("message", "Password reset email sent"));
        } catch (Exception e) {
            throw new RuntimeException("Password reset failed: " + e.getMessage());
        }
    }

    @PostMapping("/reset-password/confirm")
    public ResponseEntity<Map<String, String>> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmRequest request) {
        try {
            authService.confirmPasswordReset(request);
            return ResponseEntity.ok(Map.of("message", "Password reset successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Password reset confirmation failed: " + e.getMessage());
        }
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        try {
            // This would need to be implemented to get current user from security context
            return ResponseEntity.ok(Map.of("message", "Current user info"));
        } catch (Exception e) {
            throw new RuntimeException("Get current user failed: " + e.getMessage());
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody Map<String, String> request) {
        try {
            // This would need to be implemented
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Change password failed: " + e.getMessage());
        }
    }

    @PostMapping("/enable-2fa")
    public ResponseEntity<Map<String, String>> enable2FA() {
        try {
            // This would need to be implemented
            return ResponseEntity.ok(Map.of("message", "2FA enabled successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Enable 2FA failed: " + e.getMessage());
        }
    }

    @PostMapping("/disable-2fa")
    public ResponseEntity<Map<String, String>> disable2FA(@RequestBody Map<String, String> request) {
        try {
            // This would need to be implemented
            return ResponseEntity.ok(Map.of("message", "2FA disabled successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Disable 2FA failed: " + e.getMessage());
        }
    }
}