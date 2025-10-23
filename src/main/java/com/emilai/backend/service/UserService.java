package com.emilai.backend.service;

import com.emilai.backend.dto.UserRegistrationRequest;
import com.emilai.backend.model.Company;
import com.emilai.backend.model.Role;
import com.emilai.backend.model.User;
import com.emilai.backend.repository.CompanyRepository;
import com.emilai.backend.repository.RoleRepository;
import com.emilai.backend.repository.UserRepository;
import com.emilai.backend.security.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PasswordValidator passwordValidator;
    private final InputValidationService inputValidationService;
    private final RateLimitingService rateLimitingService;
    private final SecurityAuditService securityAuditService;
    private final DataEncryptionService dataEncryptionService;

    @Autowired
    public UserService(UserRepository userRepository, 
                       CompanyRepository companyRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder,
                       EmailService emailService,
                       PasswordValidator passwordValidator,
                       InputValidationService inputValidationService,
                       RateLimitingService rateLimitingService,
                       SecurityAuditService securityAuditService,
                       DataEncryptionService dataEncryptionService) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.passwordValidator = passwordValidator;
        this.inputValidationService = inputValidationService;
        this.rateLimitingService = rateLimitingService;
        this.securityAuditService = securityAuditService;
        this.dataEncryptionService = dataEncryptionService;
    }

    public User registerUser(UserRegistrationRequest request, String ipAddress, String userAgent) {
        // Rate limiting check
        if (!rateLimitingService.isRegistrationAllowed(request.getEmail())) {
            securityAuditService.logRateLimitExceeded("REGISTRATION", request.getEmail(), ipAddress, userAgent);
            throw new RuntimeException("Too many registration attempts. Please try again later.");
        }

        // Input validation
        InputValidationService.ValidationResult emailValidation = inputValidationService.validateEmail(request.getEmail());
        if (!emailValidation.isValid()) {
            securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, emailValidation.getErrorMessage());
            throw new RuntimeException("Invalid email: " + emailValidation.getErrorMessage());
        }

        InputValidationService.ValidationResult firstNameValidation = inputValidationService.validateName(request.getFirstName(), "First name");
        if (!firstNameValidation.isValid()) {
            securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, firstNameValidation.getErrorMessage());
            throw new RuntimeException("Invalid first name: " + firstNameValidation.getErrorMessage());
        }

        InputValidationService.ValidationResult lastNameValidation = inputValidationService.validateName(request.getLastName(), "Last name");
        if (!lastNameValidation.isValid()) {
            securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, lastNameValidation.getErrorMessage());
            throw new RuntimeException("Invalid last name: " + lastNameValidation.getErrorMessage());
        }

        // Password validation
        PasswordValidator.PasswordValidationResult passwordValidation = passwordValidator.validatePassword(request.getPassword());
        if (!passwordValidation.isValid()) {
            securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, passwordValidation.getErrorMessage());
            throw new RuntimeException("Invalid password: " + passwordValidation.getErrorMessage());
        }

        // Validate company exists
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> {
                    securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, "Company not found");
                    return new RuntimeException("Company not found");
                });

        // Validate role exists
        Role role = roleRepository.findByName(request.getRoleName())
                .orElseThrow(() -> {
                    securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, "Role not found");
                    return new RuntimeException("Role not found");
                });

        // Check if user already exists
        if (userRepository.existsByEmailAndCompanyId(request.getEmail(), request.getCompanyId())) {
            securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, "User already exists");
            throw new RuntimeException("User with this email already exists in the company");
        }

        try {
            // Create user with sanitized inputs
            User user = new User();
            user.setFirstName(inputValidationService.sanitizeInput(request.getFirstName()));
            user.setLastName(inputValidationService.sanitizeInput(request.getLastName()));
            user.setEmail(inputValidationService.sanitizeInput(request.getEmail()));
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            user.setPhoneNumber(inputValidationService.sanitizeInput(request.getPhoneNumber()));
            user.setCompany(company);
            user.setRole(role);

            // Generate secure email verification token
            String verificationToken = dataEncryptionService.generateSecureToken();
            user.setEmailVerificationToken(verificationToken);
            user.setEmailVerificationExpires(LocalDateTime.now().plusHours(24));

            User savedUser = userRepository.save(user);

            // Send verification email
            emailService.sendEmailVerification(user.getEmail(), verificationToken);

            // Log successful registration
            securityAuditService.logRegistrationAttempt(request.getEmail(), true, ipAddress, userAgent, null);
            rateLimitingService.recordRegistrationAttempt(request.getEmail(), true);

            return savedUser;
        } catch (Exception e) {
            securityAuditService.logRegistrationAttempt(request.getEmail(), false, ipAddress, userAgent, e.getMessage());
            rateLimitingService.recordRegistrationAttempt(request.getEmail(), false);
            throw new RuntimeException("Registration failed: " + e.getMessage());
        }
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User findByEmailAndCompany(String email, UUID companyId) {
        return userRepository.findByEmailAndCompanyId(email, companyId)
                .orElseThrow(() -> new RuntimeException("User not found in this company"));
    }

    public User findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public List<User> findByCompanyId(UUID companyId) {
        return userRepository.findByCompanyId(companyId);
    }

    public List<User> findActiveUsersByCompanyId(UUID companyId) {
        return userRepository.findActiveUsersByCompanyId(companyId);
    }

    public User verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        if (user.getEmailVerificationExpires().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Verification token has expired");
        }

        user.setEmailVerified(true);
        user.setEmailVerificationToken(null);
        user.setEmailVerificationExpires(null);

        return userRepository.save(user);
    }

    public void initiatePasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String resetToken = UUID.randomUUID().toString();
        user.setResetPasswordToken(resetToken);
        user.setResetPasswordExpires(LocalDateTime.now().plusHours(1));

        userRepository.save(user);

        emailService.sendPasswordResetEmail(user.getEmail(), resetToken);
    }

    public User resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetPasswordToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));

        if (user.getResetPasswordExpires().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Reset token has expired");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpires(null);

        return userRepository.save(user);
    }

    public User updateUser(UUID userId, User userUpdates) {
        User user = findById(userId);
        
        if (userUpdates.getFirstName() != null) {
            user.setFirstName(userUpdates.getFirstName());
        }
        if (userUpdates.getLastName() != null) {
            user.setLastName(userUpdates.getLastName());
        }
        if (userUpdates.getPhoneNumber() != null) {
            user.setPhoneNumber(userUpdates.getPhoneNumber());
        }
        if (userUpdates.getProfilePictureUrl() != null) {
            user.setProfilePictureUrl(userUpdates.getProfilePictureUrl());
        }

        return userRepository.save(user);
    }

    public void deactivateUser(UUID userId) {
        User user = findById(userId);
        user.setIsActive(false);
        userRepository.save(user);
    }

    public void activateUser(UUID userId) {
        User user = findById(userId);
        user.setIsActive(true);
        userRepository.save(user);
    }

    public long countUsersByCompany(UUID companyId) {
        return userRepository.countByCompanyId(companyId);
    }

    public boolean isUserInCompany(UUID userId, UUID companyId) {
        User user = findById(userId);
        return user.getCompany().getId().equals(companyId);
    }

    public User createGoogleUser(String email, String firstName, String lastName, 
                                String googleId, String profilePictureUrl, Company company) {
        // Get default role (HR_MANAGER)
        Role defaultRole = roleRepository.findByName(Role.HR_MANAGER)
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setGoogleId(googleId);
        user.setGoogleEmail(email);
        user.setProfilePictureUrl(profilePictureUrl);
        user.setCompany(company);
        user.setRole(defaultRole);
        user.setEmailVerified(true); // Google users are pre-verified

        return userRepository.save(user);
    }
}
