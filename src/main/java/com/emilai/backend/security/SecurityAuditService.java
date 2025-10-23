package com.emilai.backend.security;

import com.emilai.backend.model.AuditLog;
import com.emilai.backend.repository.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Transactional
public class SecurityAuditService {

    private final AuditLogRepository auditLogRepository;

    @Autowired
    public SecurityAuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logSecurityEvent(String event, String details, String userId, String ipAddress, String userAgent) {
        AuditLog auditLog = new AuditLog();
        auditLog.setEventType("SECURITY");
        auditLog.setAction(event);
        auditLog.setDetails(details);
        auditLog.setUserId(userId != null ? UUID.fromString(userId) : null);
        auditLog.setIpAddress(ipAddress);
        auditLog.setUserAgent(userAgent);
        auditLog.setTimestamp(LocalDateTime.now());
        auditLog.setSeverity("HIGH");
        
        auditLogRepository.save(auditLog);
    }

    public void logLoginAttempt(String email, boolean successful, String ipAddress, String userAgent, String failureReason) {
        String event = successful ? "LOGIN_SUCCESS" : "LOGIN_FAILED";
        String details = successful ? 
            "User logged in successfully" : 
            "Login failed: " + (failureReason != null ? failureReason : "Invalid credentials");
        
        logSecurityEvent(event, details, null, ipAddress, userAgent);
    }

    public void logRegistrationAttempt(String email, boolean successful, String ipAddress, String userAgent, String failureReason) {
        String event = successful ? "REGISTRATION_SUCCESS" : "REGISTRATION_FAILED";
        String details = successful ? 
            "User registration successful" : 
            "Registration failed: " + (failureReason != null ? failureReason : "Unknown error");
        
        logSecurityEvent(event, details, null, ipAddress, userAgent);
    }

    public void logPasswordChange(String userId, boolean successful, String ipAddress, String userAgent) {
        String event = successful ? "PASSWORD_CHANGE_SUCCESS" : "PASSWORD_CHANGE_FAILED";
        String details = successful ? 
            "Password changed successfully" : 
            "Password change failed";
        
        logSecurityEvent(event, details, userId, ipAddress, userAgent);
    }

    public void logEmailVerification(String email, boolean successful, String ipAddress, String userAgent) {
        String event = successful ? "EMAIL_VERIFICATION_SUCCESS" : "EMAIL_VERIFICATION_FAILED";
        String details = successful ? 
            "Email verification successful" : 
            "Email verification failed";
        
        logSecurityEvent(event, details, null, ipAddress, userAgent);
    }

    public void logSuspiciousActivity(String activity, String details, String userId, String ipAddress, String userAgent) {
        logSecurityEvent("SUSPICIOUS_ACTIVITY", 
            "Activity: " + activity + " | Details: " + details, 
            userId, ipAddress, userAgent);
    }

    public void logRateLimitExceeded(String action, String identifier, String ipAddress, String userAgent) {
        logSecurityEvent("RATE_LIMIT_EXCEEDED", 
            "Action: " + action + " | Identifier: " + identifier, 
            null, ipAddress, userAgent);
    }

    public void logDataAccess(String dataType, String action, String userId, String ipAddress, String userAgent) {
        logSecurityEvent("DATA_ACCESS", 
            "Data Type: " + dataType + " | Action: " + action, 
            userId, ipAddress, userAgent);
    }

    public void logDataModification(String dataType, String action, String userId, String ipAddress, String userAgent) {
        logSecurityEvent("DATA_MODIFICATION", 
            "Data Type: " + dataType + " | Action: " + action, 
            userId, ipAddress, userAgent);
    }

    public void logAccountLockout(String email, String reason, String ipAddress, String userAgent) {
        logSecurityEvent("ACCOUNT_LOCKOUT", 
            "Email: " + email + " | Reason: " + reason, 
            null, ipAddress, userAgent);
    }

    public void logAccountUnlock(String email, String userId, String ipAddress, String userAgent) {
        logSecurityEvent("ACCOUNT_UNLOCK", 
            "Email: " + email, 
            userId, ipAddress, userAgent);
    }

    public void logSessionCreation(String userId, String ipAddress, String userAgent) {
        logSecurityEvent("SESSION_CREATED", 
            "User session created", 
            userId, ipAddress, userAgent);
    }

    public void logSessionDestruction(String userId, String ipAddress, String userAgent) {
        logSecurityEvent("SESSION_DESTROYED", 
            "User session destroyed", 
            userId, ipAddress, userAgent);
    }

    public void logFailedAccess(String resource, String reason, String ipAddress, String userAgent) {
        logSecurityEvent("ACCESS_DENIED", 
            "Resource: " + resource + " | Reason: " + reason, 
            null, ipAddress, userAgent);
    }

    public void logAdminAction(String action, String details, String adminUserId, String ipAddress, String userAgent) {
        logSecurityEvent("ADMIN_ACTION", 
            "Action: " + action + " | Details: " + details, 
            adminUserId, ipAddress, userAgent);
    }

    public void logDataBreachAttempt(String details, String ipAddress, String userAgent) {
        logSecurityEvent("DATA_BREACH_ATTEMPT", 
            "Details: " + details, 
            null, ipAddress, userAgent);
    }

    public void logSystemEvent(String event, String details, String severity) {
        AuditLog auditLog = new AuditLog();
        auditLog.setEventType("SYSTEM");
        auditLog.setAction(event);
        auditLog.setDetails(details);
        auditLog.setTimestamp(LocalDateTime.now());
        auditLog.setSeverity(severity);
        
        auditLogRepository.save(auditLog);
    }

    public String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    public String getUserAgent(HttpServletRequest request) {
        return request.getHeader("User-Agent");
    }
}
