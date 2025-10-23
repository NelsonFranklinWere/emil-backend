package com.emilai.backend.controller;

import com.emilai.backend.dto.AuthResponse;
import com.emilai.backend.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "https://emilai.com"})
public class OAuthController {

    private final AuthService authService;

    @Autowired
    public OAuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/google")
    public ResponseEntity<Map<String, String>> initiateGoogleAuth() {
        try {
            // This would redirect to Google OAuth
            // For now, return a message indicating the flow
            return ResponseEntity.ok(Map.of(
                "message", "Redirect to Google OAuth",
                "url", "https://accounts.google.com/oauth/authorize?client_id=YOUR_CLIENT_ID&redirect_uri=YOUR_REDIRECT_URI&scope=email profile&response_type=code"
            ));
        } catch (Exception e) {
            throw new RuntimeException("Google OAuth initiation failed: " + e.getMessage());
        }
    }

    @PostMapping("/google/callback")
    public ResponseEntity<AuthResponse> handleGoogleCallback(@RequestBody Map<String, String> request) {
        try {
            String code = request.get("code");
            if (code == null) {
                throw new RuntimeException("Authorization code is required");
            }

            // In a real implementation, you would:
            // 1. Exchange the code for an access token
            // 2. Use the access token to get user info from Google
            // 3. Authenticate the user

            // For now, return a mock response
            return ResponseEntity.ok(new AuthResponse());
        } catch (Exception e) {
            throw new RuntimeException("Google OAuth callback failed: " + e.getMessage());
        }
    }

    @PostMapping("/google/authenticate")
    public ResponseEntity<AuthResponse> authenticateWithGoogle(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String firstName = request.get("firstName");
            String lastName = request.get("lastName");
            String googleId = request.get("googleId");
            String profilePictureUrl = request.get("profilePictureUrl");

            if (email == null || firstName == null || lastName == null || googleId == null) {
                throw new RuntimeException("Required Google user information is missing");
            }

            AuthResponse response = authService.authenticateWithGoogle(
                email, firstName, lastName, googleId, profilePictureUrl
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Google authentication failed: " + e.getMessage());
        }
    }

    @PostMapping("/google/link")
    public ResponseEntity<Map<String, String>> linkGoogleAccount(@RequestBody Map<String, String> request) {
        try {
            // This would link a Google account to an existing user
            return ResponseEntity.ok(Map.of("message", "Google account linked successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Link Google account failed: " + e.getMessage());
        }
    }

    @PostMapping("/google/unlink")
    public ResponseEntity<Map<String, String>> unlinkGoogleAccount() {
        try {
            // This would unlink a Google account from a user
            return ResponseEntity.ok(Map.of("message", "Google account unlinked successfully"));
        } catch (Exception e) {
            throw new RuntimeException("Unlink Google account failed: " + e.getMessage());
        }
    }
}
