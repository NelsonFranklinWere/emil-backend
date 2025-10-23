package com.emilai.backend.service;

import com.emilai.backend.model.AuditLog;
import com.emilai.backend.repository.AuditLogRepository;
import com.emilai.backend.security.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Autowired
    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logAdminAction(String action, String targetType, String targetId, 
                              String targetName, String details, HttpServletRequest request) {
        try {
            UserPrincipal admin = getCurrentAdmin();
            if (admin != null) {
                AuditLog auditLog = new AuditLog(
                    admin.getId(),
                    admin.getUsername(),
                    action,
                    targetType,
                    targetId,
                    targetName,
                    details,
                    getClientIpAddress(request),
                    request.getHeader("User-Agent")
                );
                auditLogRepository.save(auditLog);
            }
        } catch (Exception e) {
            // Log audit failure but don't break the main operation
            System.err.println("Failed to log admin action: " + e.getMessage());
        }
    }

    public void logAdminLogin(HttpServletRequest request) {
        logAdminAction("LOGIN", "SYSTEM", null, "Admin Login", "Admin logged in", request);
    }

    public void logAdminLogout(HttpServletRequest request) {
        logAdminAction("LOGOUT", "SYSTEM", null, "Admin Logout", "Admin logged out", request);
    }

    public void logFailedAccess(HttpServletRequest request, String reason) {
        try {
            AuditLog auditLog = new AuditLog(
                null,
                "UNKNOWN",
                "FAILED_ACCESS",
                "ADMIN_PANEL",
                null,
                "Unauthorized Access Attempt",
                "Reason: " + reason,
                getClientIpAddress(request),
                request.getHeader("User-Agent")
            );
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Failed to log failed access: " + e.getMessage());
        }
    }

    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAllOrderByCreatedAtDesc(pageable);
    }

    public Page<AuditLog> getAuditLogsByAdmin(UUID adminId, Pageable pageable) {
        return auditLogRepository.findByAdminId(adminId, pageable);
    }

    public Page<AuditLog> getAuditLogsByAction(String action, Pageable pageable) {
        return auditLogRepository.findByAction(action, pageable);
    }

    public Page<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findByDateRange(startDate, endDate, pageable);
    }

    private UserPrincipal getCurrentAdmin() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserPrincipal) {
                return (UserPrincipal) principal;
            }
        } catch (Exception e) {
            // Ignore authentication errors
        }
        return null;
    }

    private String getClientIpAddress(HttpServletRequest request) {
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
}
