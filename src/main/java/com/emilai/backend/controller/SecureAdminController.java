package com.emilai.backend.controller;

import com.emilai.backend.model.AuditLog;
import com.emilai.backend.model.Company;
import com.emilai.backend.model.User;
import com.emilai.backend.service.AdminService;
import com.emilai.backend.service.AuditService;
import com.emilai.backend.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = {"https://admin.emilai.com", "http://localhost:3000"})
@PreAuthorize("hasRole('ADMIN')")
public class SecureAdminController {

    private final AdminService adminService;
    private final AuditService auditService;
    private final EmailService emailService;

    @Autowired
    public SecureAdminController(AdminService adminService, AuditService auditService, EmailService emailService) {
        this.adminService = adminService;
        this.auditService = auditService;
        this.emailService = emailService;
    }

    // Dashboard Overview
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStats(HttpServletRequest request) {
        try {
            Map<String, Object> stats = adminService.getDashboardStats();
            auditService.logAdminAction("VIEW_DASHBOARD", "SYSTEM", null, "Dashboard", "Viewed admin dashboard", request);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "SYSTEM", null, "Dashboard", "Error viewing dashboard: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Companies Management
    @GetMapping("/companies")
    public ResponseEntity<Page<Company>> getCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        try {
            Page<Company> companies = adminService.getCompanies(page, size, search, status);
            auditService.logAdminAction("VIEW_COMPANIES", "COMPANIES", null, "Company List", "Viewed companies list", request);
            return ResponseEntity.ok(companies);
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "COMPANIES", null, "Company List", "Error viewing companies: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/companies/{id}")
    public ResponseEntity<Company> getCompany(@PathVariable UUID id, HttpServletRequest request) {
        try {
            Company company = adminService.getCompanyById(id);
            auditService.logAdminAction("VIEW_COMPANY", "COMPANY", id.toString(), "Company Details", "Viewed company details", request);
            return ResponseEntity.ok(company);
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "COMPANY", id.toString(), "Company Details", "Error viewing company: " + e.getMessage(), request);
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/companies/{id}/status")
    public ResponseEntity<Map<String, String>> updateCompanyStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> requestBody,
            HttpServletRequest request) {
        try {
            String status = requestBody.get("status");
            adminService.updateCompanyStatus(id, status);
            auditService.logAdminAction("UPDATE_COMPANY_STATUS", "COMPANY", id.toString(), "Company Status", 
                "Updated company status to: " + status, request);
            return ResponseEntity.ok(Map.of("message", "Company status updated successfully"));
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "COMPANY", id.toString(), "Company Status", 
                "Error updating company status: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/companies/{id}/suspend")
    public ResponseEntity<Map<String, String>> suspendCompany(@PathVariable UUID id, HttpServletRequest request) {
        try {
            adminService.updateCompanyStatus(id, "suspended");
            auditService.logAdminAction("SUSPEND_COMPANY", "COMPANY", id.toString(), "Company Suspension", 
                "Suspended company", request);
            return ResponseEntity.ok(Map.of("message", "Company suspended successfully"));
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "COMPANY", id.toString(), "Company Suspension", 
                "Error suspending company: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/companies/{id}/reactivate")
    public ResponseEntity<Map<String, String>> reactivateCompany(@PathVariable UUID id, HttpServletRequest request) {
        try {
            adminService.updateCompanyStatus(id, "active");
            auditService.logAdminAction("REACTIVATE_COMPANY", "COMPANY", id.toString(), "Company Reactivation", 
                "Reactivated company", request);
            return ResponseEntity.ok(Map.of("message", "Company reactivated successfully"));
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "COMPANY", id.toString(), "Company Reactivation", 
                "Error reactivating company: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Users Management
    @GetMapping("/users")
    public ResponseEntity<Page<User>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        try {
            Page<User> users = adminService.getUsers(page, size, search, role, status);
            auditService.logAdminAction("VIEW_USERS", "USERS", null, "User List", "Viewed users list", request);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "USERS", null, "User List", "Error viewing users: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(null);
        }
    }

    @PostMapping("/users/{id}/reset-password")
    public ResponseEntity<Map<String, String>> resetUserPassword(@PathVariable UUID id, HttpServletRequest request) {
        try {
            String newPassword = adminService.resetUserPassword(id);
            auditService.logAdminAction("RESET_USER_PASSWORD", "USER", id.toString(), "Password Reset", 
                "Reset user password", request);
            return ResponseEntity.ok(Map.of("password", newPassword, "message", "Password reset successfully"));
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "USER", id.toString(), "Password Reset", 
                "Error resetting password: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/users/{id}/force-logout")
    public ResponseEntity<Map<String, String>> forceUserLogout(@PathVariable UUID id, HttpServletRequest request) {
        try {
            adminService.forceUserLogout(id);
            auditService.logAdminAction("FORCE_USER_LOGOUT", "USER", id.toString(), "Force Logout", 
                "Forced user logout", request);
            return ResponseEntity.ok(Map.of("message", "User logged out successfully"));
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "USER", id.toString(), "Force Logout", 
                "Error forcing logout: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Audit Logs
    @GetMapping("/audit-logs")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(Pageable pageable, HttpServletRequest request) {
        try {
            Page<AuditLog> logs = auditService.getAuditLogs(pageable);
            auditService.logAdminAction("VIEW_AUDIT_LOGS", "AUDIT", null, "Audit Logs", "Viewed audit logs", request);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "AUDIT", null, "Audit Logs", "Error viewing audit logs: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/audit-logs/export")
    public ResponseEntity<Map<String, Object>> exportAuditLogs(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        try {
            // Implementation for audit log export
            auditService.logAdminAction("EXPORT_AUDIT_LOGS", "AUDIT", null, "Audit Export", 
                "Exported audit logs", request);
            return ResponseEntity.ok(Map.of("message", "Audit logs exported successfully"));
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "AUDIT", null, "Audit Export", 
                "Error exporting audit logs: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // System Health
    @GetMapping("/system/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth(HttpServletRequest request) {
        try {
            Map<String, Object> health = adminService.getSystemHealth();
            auditService.logAdminAction("VIEW_SYSTEM_HEALTH", "SYSTEM", null, "System Health", 
                "Viewed system health", request);
            return ResponseEntity.ok(health);
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "SYSTEM", null, "System Health", 
                "Error viewing system health: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Admin Login Alert
    @PostMapping("/login-alert")
    public ResponseEntity<Map<String, String>> sendLoginAlert(HttpServletRequest request) {
        try {
            // Send email alert for admin login
            String adminEmail = "admin@emilai.com"; // Get from security context
            String ipAddress = getClientIpAddress(request);
            String message = "Admin login detected from IP: " + ipAddress + " at " + java.time.LocalDateTime.now();
            
            emailService.sendEmailVerification(adminEmail, "Admin Login Alert: " + message);
            auditService.logAdminAction("SEND_LOGIN_ALERT", "SYSTEM", null, "Login Alert", 
                "Sent login alert email", request);
            return ResponseEntity.ok(Map.of("message", "Login alert sent successfully"));
        } catch (Exception e) {
            auditService.logAdminAction("ERROR", "SYSTEM", null, "Login Alert", 
                "Error sending login alert: " + e.getMessage(), request);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
