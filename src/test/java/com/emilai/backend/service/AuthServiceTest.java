package com.emilai.backend.service;

import com.emilai.backend.dto.*;
import com.emilai.backend.model.*;
import com.emilai.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    private Company testCompany;
    private User testUser;
    private Role testRole;

    @BeforeEach
    void setUp() {
        testRole = new Role();
        testRole.setId(UUID.randomUUID());
        testRole.setName("HR_MANAGER");
        testRole.setDescription("HR Manager");

        testCompany = new Company();
        testCompany.setId(UUID.randomUUID());
        testCompany.setName("Test Company");
        testCompany.setEmail("test@company.com");
        testCompany.setCompanyName("Test Company");
        testCompany.setIndustry("Technology");
        testCompany.setCompanySize("11-50");

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john@company.com");
        testUser.setCompany(testCompany);
        testUser.setRole(testRole);
        testUser.setEmailVerified(true);
        testUser.setIsActive(true);
    }

    @Test
    void testRegisterCompany_Success() {
        // Arrange
        CompanyRegistrationRequest request = new CompanyRegistrationRequest();
        request.setCompanyName("New Company");
        request.setEmail("new@company.com");
        request.setPassword("password123");
        request.setIndustry("Technology");
        request.setCompanySize("11-50");

        when(companyRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(companyRepository.save(any(Company.class))).thenReturn(testCompany);
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(testRole));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh-token");
        when(jwtService.getAccessTokenExpiration()).thenReturn(900L);

        // Act
        AuthResponse response = authService.registerCompany(request);

        // Assert
        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals(900L, response.getExpiresIn());
        assertNotNull(response.getUser());
        assertNotNull(response.getCompany());

        verify(companyRepository).save(any(Company.class));
        verify(userRepository).save(any(User.class));
        verify(emailService).sendCompanyVerificationEmail(anyString(), anyString(), anyString());
    }

    @Test
    void testLogin_Success() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("john@company.com");
        request.setPassword("password123");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("refresh-token");
        when(jwtService.getAccessTokenExpiration()).thenReturn(900L);

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals(900L, response.getExpiresIn());

        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void testLogin_UserNotActive() {
        // Arrange
        testUser.setIsActive(false);
        LoginRequest request = new LoginRequest();
        request.setEmail("john@company.com");
        request.setPassword("password123");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("User account is deactivated", exception.getMessage());
    }

    @Test
    void testLogin_EmailNotVerified() {
        // Arrange
        testUser.setEmailVerified(false);
        LoginRequest request = new LoginRequest();
        request.setEmail("john@company.com");
        request.setPassword("password123");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.login(request);
        });

        assertEquals("Please verify your email before logging in", exception.getMessage());
    }

    @Test
    void testRefreshToken_Success() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("valid-refresh-token");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("valid-refresh-token");
        refreshToken.setUser(testUser);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshToken.setIsRevoked(false);

        when(refreshTokenRepository.findValidToken(anyString(), any(LocalDateTime.class)))
                .thenReturn(Optional.of(refreshToken));
        when(jwtService.generateAccessToken(any(User.class))).thenReturn("new-access-token");
        when(jwtService.generateRefreshToken(any(User.class))).thenReturn("new-refresh-token");
        when(jwtService.getAccessTokenExpiration()).thenReturn(900L);

        // Act
        AuthResponse response = authService.refreshToken(request);

        // Assert
        assertNotNull(response);
        assertEquals("new-access-token", response.getAccessToken());
        assertEquals("new-refresh-token", response.getRefreshToken());
        assertEquals(900L, response.getExpiresIn());

        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void testVerifyEmail_Success() {
        // Arrange
        String token = "verification-token";
        testUser.setEmailVerificationToken(token);
        testUser.setEmailVerificationExpires(LocalDateTime.now().plusHours(1));

        when(userRepository.findByEmailVerificationToken(anyString())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        authService.verifyEmail(token);

        // Assert
        assertTrue(testUser.getEmailVerified());
        assertNull(testUser.getEmailVerificationToken());
        assertNull(testUser.getEmailVerificationExpires());

        verify(userRepository).save(testUser);
        verify(emailService).sendWelcomeEmail(anyString(), anyString(), anyString());
    }

    @Test
    void testResetPassword_Success() {
        // Arrange
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail("john@company.com");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        authService.resetPassword(request);

        // Assert
        assertNotNull(testUser.getResetPasswordToken());
        assertNotNull(testUser.getResetPasswordExpires());

        verify(userRepository).save(testUser);
        verify(emailService).sendPasswordResetEmail(anyString(), anyString());
    }

    @Test
    void testConfirmPasswordReset_Success() {
        // Arrange
        PasswordResetConfirmRequest request = new PasswordResetConfirmRequest();
        request.setToken("reset-token");
        request.setPassword("newpassword123");

        testUser.setResetPasswordToken("reset-token");
        testUser.setResetPasswordExpires(LocalDateTime.now().plusHours(1));

        when(userRepository.findByResetPasswordToken(anyString())).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        authService.confirmPasswordReset(request);

        // Assert
        assertNull(testUser.getResetPasswordToken());
        assertNull(testUser.getResetPasswordExpires());

        verify(userRepository).save(testUser);
        verify(refreshTokenRepository).revokeAllTokensByUserId(any(UUID.class));
    }
}
