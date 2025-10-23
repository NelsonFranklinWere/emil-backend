package com.emilai.backend.service;

import com.emilai.backend.dto.*;
import com.emilai.backend.model.*;
import com.emilai.backend.repository.CompanyRepository;
import com.emilai.backend.repository.RefreshTokenRepository;
import com.emilai.backend.repository.RoleRepository;
import com.emilai.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Autowired
    public AuthService(UserRepository userRepository,
                       CompanyRepository companyRepository,
                       RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.emailService = emailService;
    }

    public AuthResponse registerCompany(CompanyRegistrationRequest request) {
        // Check if company already exists
        if (companyRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Company with this email already exists");
        }

        // Create company
        Company company = new Company();
        company.setName(request.getCompanyName());
        company.setEmail(request.getEmail());
        company.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        company.setCompanyName(request.getCompanyName());
        company.setIndustry(request.getIndustry());
        company.setCompanySize(request.getCompanySize());
        company.setWebsite(request.getWebsite());
        company.setPhoneNumber(request.getPhoneNumber());
        company.setAddress(request.getAddress());
        company.setCity(request.getCity());
        company.setState(request.getState());
        company.setCountry(request.getCountry());
        company.setPostalCode(request.getPostalCode());

        // Generate verification token
        String verificationToken = UUID.randomUUID().toString();
        company.setVerificationToken(verificationToken);
        company.setVerificationExpires(LocalDateTime.now().plusDays(7));

        Company savedCompany = companyRepository.save(company);

        // Send verification email
        emailService.sendCompanyVerificationEmail(company.getEmail(), company.getCompanyName(), verificationToken);

        // Create admin user for the company
        Role adminRole = roleRepository.findByName(Role.ADMIN)
                .orElseThrow(() -> new RuntimeException("Admin role not found"));

        User adminUser = new User();
        adminUser.setFirstName("Admin");
        adminUser.setLastName("User");
        adminUser.setEmail(company.getEmail());
        adminUser.setPasswordHash(company.getPasswordHash());
        adminUser.setCompany(savedCompany);
        adminUser.setRole(adminRole);
        adminUser.setEmailVerified(false);

        User savedUser = userRepository.save(adminUser);

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(savedUser);
        String refreshToken = jwtService.generateRefreshToken(savedUser);

        // Save refresh token
        saveRefreshToken(refreshToken, savedUser, null, null);

        return createAuthResponse(accessToken, refreshToken, savedUser, savedCompany);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getIsActive()) {
            throw new RuntimeException("User account is deactivated");
        }

        // Temporarily bypass email verification for testing
        // if (!user.getEmailVerified()) {
        //     throw new RuntimeException("Please verify your email before logging in");
        // }

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        // Save refresh token
        saveRefreshToken(refreshToken, user, request.getDeviceInfo(), request.getIpAddress());

        return createAuthResponse(accessToken, refreshToken, user, user.getCompany());
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findValidToken(request.getRefreshToken(), LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        User user = refreshToken.getUser();

        if (!user.getIsActive()) {
            throw new RuntimeException("User account is deactivated");
        }

        // Generate new tokens
        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        // Revoke old refresh token
        refreshToken.setIsRevoked(true);
        refreshTokenRepository.save(refreshToken);

        // Save new refresh token
        saveRefreshToken(newRefreshToken, user, null, null);

        return createAuthResponse(newAccessToken, newRefreshToken, user, user.getCompany());
    }

    public void logout(String refreshToken) {
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElse(null);

        if (token != null) {
            token.setIsRevoked(true);
            refreshTokenRepository.save(token);
        }
    }

    public void logoutAllDevices(UUID userId) {
        refreshTokenRepository.revokeAllTokensByUserId(userId);
    }

    public void verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        if (user.getEmailVerificationExpires().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Verification token has expired");
        }

        user.setEmailVerified(true);
        user.setEmailVerificationToken(null);
        user.setEmailVerificationExpires(null);
        userRepository.save(user);

        // Send welcome email
        emailService.sendWelcomeEmail(user.getEmail(), user.getFirstName(), user.getCompany().getCompanyName());
    }

    public void resetPassword(PasswordResetRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String resetToken = UUID.randomUUID().toString();
        user.setResetPasswordToken(resetToken);
        user.setResetPasswordExpires(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
    }

    public void confirmPasswordReset(PasswordResetConfirmRequest request) {
        User user = userRepository.findByResetPasswordToken(request.getToken())
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));

        if (user.getResetPasswordExpires().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset token has expired");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpires(null);
        userRepository.save(user);

        // Revoke all refresh tokens for security
        refreshTokenRepository.revokeAllTokensByUserId(user.getId());
    }

    public AuthResponse authenticateWithGoogle(String email, String firstName, String lastName, 
                                             String googleId, String profilePictureUrl) {
        // Check if user exists
        Optional<User> existingUser = userRepository.findByGoogleId(googleId);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            if (!user.getIsActive()) {
                throw new RuntimeException("User account is deactivated");
            }

            String accessToken = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);
            saveRefreshToken(refreshToken, user, null, null);

            return createAuthResponse(accessToken, refreshToken, user, user.getCompany());
        }

        // Check if user exists by email
        Optional<User> userByEmail = userRepository.findByEmail(email);
        if (userByEmail.isPresent()) {
            User user = userByEmail.get();
            // Link Google account to existing user
            user.setGoogleId(googleId);
            user.setGoogleEmail(email);
            user.setProfilePictureUrl(profilePictureUrl);
            userRepository.save(user);

            String accessToken = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);
            saveRefreshToken(refreshToken, user, null, null);

            return createAuthResponse(accessToken, refreshToken, user, user.getCompany());
        }

        // Create new user - need to determine company
        // For now, we'll require company domain verification
        throw new RuntimeException("Please register your company first or contact support to link your Google account");
    }

    private void saveRefreshToken(String token, User user, String deviceInfo, String ipAddress) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(jwtService.getRefreshTokenExpiration()));
        refreshToken.setUser(user);
        refreshToken.setDeviceInfo(deviceInfo);
        refreshToken.setIpAddress(ipAddress);
        refreshTokenRepository.save(refreshToken);
    }

    private AuthResponse createAuthResponse(String accessToken, String refreshToken, User user, Company company) {
        AuthResponse response = new AuthResponse();
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(jwtService.getAccessTokenExpiration());

        // Set user info
        AuthResponse.UserInfo userInfo = new AuthResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setFirstName(user.getFirstName());
        userInfo.setLastName(user.getLastName());
        userInfo.setEmail(user.getEmail());
        userInfo.setRole(user.getRole().getName());
        userInfo.setEmailVerified(user.getEmailVerified());
        userInfo.setProfilePictureUrl(user.getProfilePictureUrl());
        response.setUser(userInfo);

        // Set company info
        AuthResponse.CompanyInfo companyInfo = new AuthResponse.CompanyInfo();
        companyInfo.setId(company.getId());
        companyInfo.setName(company.getCompanyName());
        companyInfo.setDomain(company.getDomain());
        companyInfo.setIsVerified(company.getIsVerified());
        companyInfo.setIndustry(company.getIndustry());
        companyInfo.setCompanySize(company.getCompanySize());
        response.setCompany(companyInfo);

        return response;
    }
}