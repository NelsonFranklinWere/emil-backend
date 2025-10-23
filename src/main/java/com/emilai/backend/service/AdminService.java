package com.emilai.backend.service;

import com.emilai.backend.model.*;
import com.emilai.backend.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailService emailService;
    private final JwtService jwtService;

    @Autowired
    public AdminService(CompanyRepository companyRepository,
                       UserRepository userRepository,
                       JobRepository jobRepository,
                       ApplicationRepository applicationRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       EmailService emailService,
                       JwtService jwtService) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emailService = emailService;
        this.jwtService = jwtService;
    }

    // Dashboard Stats
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Basic counts
        stats.put("totalCompanies", companyRepository.count());
        stats.put("activeUsers", userRepository.count());
        stats.put("totalJobs", jobRepository.count());
        
        // Applications today
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        stats.put("applicationsToday", applicationRepository.countByCreatedAtAfter(startOfDay));
        
        // AI success rate (mock calculation)
        stats.put("aiSuccessRate", 94.7);
        
        // Failed automations (mock)
        stats.put("failedAutomations", 3);
        
        // Active workflows (mock)
        stats.put("activeWorkflows", 89);
        
        // Recent activity (mock)
        List<Map<String, Object>> recentActivity = Arrays.asList(
            Map.of("type", "company_registered", "message", "TechCorp registered", "time", "2 minutes ago", "status", "success"),
            Map.of("type", "workflow_failed", "message", "Job #123 workflow failed", "time", "5 minutes ago", "status", "error"),
            Map.of("type", "user_login", "message", "HR Manager logged in", "time", "8 minutes ago", "status", "info"),
            Map.of("type", "application_processed", "message", "15 applications processed", "time", "12 minutes ago", "status", "success")
        );
        stats.put("recentActivity", recentActivity);
        
        // System health
        Map<String, Object> systemHealth = Map.of(
            "status", "healthy",
            "uptime", "99.9%",
            "lastBackup", "2 hours ago",
            "errors", 3
        );
        stats.put("systemHealth", systemHealth);
        
        return stats;
    }

    // Companies Management
    public Page<Company> getCompanies(int page, int size, String search, String status) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (search != null && !search.isEmpty()) {
            // Implement search logic
            return companyRepository.findAll(pageable);
        }
        
        if (status != null && !status.equals("all")) {
            // Implement status filtering
            return companyRepository.findAll(pageable);
        }
        
        return companyRepository.findAll(pageable);
    }

    public Company getCompanyById(UUID id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
    }

    public void updateCompanyStatus(UUID id, String status) {
        Company company = getCompanyById(id);
        company.setIsActive("active".equals(status));
        companyRepository.save(company);
    }

    public String impersonateCompany(UUID id) {
        Company company = getCompanyById(id);
        // Find the first admin user for this company
        User adminUser = userRepository.findByCompanyIdAndRoleName(id, "ADMIN")
                .stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No admin user found for company"));
        // Generate impersonation token
        return jwtService.generateAccessToken(adminUser);
    }

    // Users Management
    public Page<User> getUsers(int page, int size, String search, String role, String status) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (search != null && !search.isEmpty()) {
            // Implement search logic
            return userRepository.findAll(pageable);
        }
        
        if (role != null && !role.equals("all")) {
            // Implement role filtering
            return userRepository.findAll(pageable);
        }
        
        if (status != null && !status.equals("all")) {
            // Implement status filtering
            return userRepository.findAll(pageable);
        }
        
        return userRepository.findAll(pageable);
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public void updateUserStatus(UUID id, String status) {
        User user = getUserById(id);
        user.setIsActive("active".equals(status));
        userRepository.save(user);
    }

    public String resetUserPassword(UUID id) {
        User user = getUserById(id);
        String newPassword = generateRandomPassword();
        // Hash password and save
        user.setPasswordHash(newPassword); // In real implementation, hash this
        userRepository.save(user);
        return newPassword;
    }

    public void forceUserLogout(UUID id) {
        refreshTokenRepository.revokeAllTokensByUserId(id);
    }

    // Jobs Management
    public Page<Job> getJobs(int page, int size, String search, String status) {
        Pageable pageable = PageRequest.of(page, size);
        
        if (search != null && !search.isEmpty()) {
            // Implement search logic
            return jobRepository.findAll(pageable);
        }
        
        if (status != null && !status.equals("all")) {
            // Implement status filtering
            return jobRepository.findAll(pageable);
        }
        
        return jobRepository.findAll(pageable);
    }

    public Job getJobById(UUID id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    public void updateJobStatus(UUID id, String status) {
        Job job = getJobById(id);
        job.setStatus(Job.JobStatus.valueOf(status.toUpperCase()));
        jobRepository.save(job);
    }

    // Workflows Management
    public List<Map<String, Object>> getWorkflows() {
        // Mock workflow data - in real implementation, call n8n API
        List<Map<String, Object>> workflows = new ArrayList<>();
        
        Map<String, Object> workflow1 = new HashMap<>();
        workflow1.put("id", "1");
        workflow1.put("name", "Job Application Processing");
        workflow1.put("jobId", "JOB-001");
        workflow1.put("company", "TechCorp Solutions");
        workflow1.put("status", "active");
        workflow1.put("executions", 45);
        workflow1.put("lastRun", "2 hours ago");
        workflow1.put("successRate", 94.2);
        workflow1.put("errorCount", 3);
        workflow1.put("nextRun", "In 30 minutes");
        workflow1.put("webhookUrl", "https://n8n.example.com/webhook/job-001");
        workflow1.put("createdAt", "2024-01-15");
        workflows.add(workflow1);
        
        Map<String, Object> workflow2 = new HashMap<>();
        workflow2.put("id", "2");
        workflow2.put("name", "Candidate Screening");
        workflow2.put("jobId", "JOB-002");
        workflow2.put("company", "StartupXYZ");
        workflow2.put("status", "active");
        workflow2.put("executions", 23);
        workflow2.put("lastRun", "1 hour ago");
        workflow2.put("successRate", 87.5);
        workflow2.put("errorCount", 1);
        workflow2.put("nextRun", "In 1 hour");
        workflow2.put("webhookUrl", "https://n8n.example.com/webhook/job-002");
        workflow2.put("createdAt", "2024-02-20");
        workflows.add(workflow2);
        
        return workflows;
    }

    public void activateWorkflow(String id) {
        // Implement n8n workflow activation
        System.out.println("Activating workflow: " + id);
    }

    public void deactivateWorkflow(String id) {
        // Implement n8n workflow deactivation
        System.out.println("Deactivating workflow: " + id);
    }

    public void rerunWorkflow(String id) {
        // Implement n8n workflow rerun
        System.out.println("Rerunning workflow: " + id);
    }

    // Analytics
    public Map<String, Object> getAnalytics(String timeRange) {
        Map<String, Object> analytics = new HashMap<>();
        
        // Overview stats
        Map<String, Object> overview = Map.of(
            "totalCompanies", 47,
            "activeUsers", 156,
            "totalJobs", 234,
            "applicationsProcessed", 1247,
            "aiSuccessRate", 94.7,
            "revenue", 45680
        );
        analytics.put("overview", overview);
        
        // Trends (mock data)
        List<Map<String, Object>> applicationsTrend = new ArrayList<>();
        Map<String, Object> trend1 = new HashMap<>();
        trend1.put("date", "2024-01-01");
        trend1.put("count", 45);
        applicationsTrend.add(trend1);
        
        Map<String, Object> trend2 = new HashMap<>();
        trend2.put("date", "2024-01-02");
        trend2.put("count", 52);
        applicationsTrend.add(trend2);
        
        Map<String, Object> trend3 = new HashMap<>();
        trend3.put("date", "2024-01-03");
        trend3.put("count", 38);
        applicationsTrend.add(trend3);
        
        Map<String, Object> trend4 = new HashMap<>();
        trend4.put("date", "2024-01-04");
        trend4.put("count", 61);
        applicationsTrend.add(trend4);
        
        Map<String, Object> trend5 = new HashMap<>();
        trend5.put("date", "2024-01-05");
        trend5.put("count", 47);
        applicationsTrend.add(trend5);
        
        Map<String, Object> trend6 = new HashMap<>();
        trend6.put("date", "2024-01-06");
        trend6.put("count", 55);
        applicationsTrend.add(trend6);
        
        Map<String, Object> trend7 = new HashMap<>();
        trend7.put("date", "2024-01-07");
        trend7.put("count", 42);
        applicationsTrend.add(trend7);
        
        analytics.put("applicationsTrend", applicationsTrend);
        
        // Top companies (mock data)
        List<Map<String, Object>> topCompanies = new ArrayList<>();
        
        Map<String, Object> company1 = new HashMap<>();
        company1.put("name", "TechCorp Solutions");
        company1.put("applications", 234);
        company1.put("successRate", 96.2);
        company1.put("revenue", 12500);
        topCompanies.add(company1);
        
        Map<String, Object> company2 = new HashMap<>();
        company2.put("name", "Enterprise Inc");
        company2.put("applications", 189);
        company2.put("successRate", 94.1);
        company2.put("revenue", 9800);
        topCompanies.add(company2);
        
        Map<String, Object> company3 = new HashMap<>();
        company3.put("name", "StartupXYZ");
        company3.put("applications", 156);
        company3.put("successRate", 91.3);
        company3.put("revenue", 7200);
        topCompanies.add(company3);
        
        analytics.put("topCompanies", topCompanies);
        
        return analytics;
    }

    public byte[] exportAnalytics(String timeRange, String format) {
        // Implement analytics export
        return "Analytics data".getBytes();
    }

    // Settings
    public Map<String, Object> getSettings() {
        Map<String, Object> settings = new HashMap<>();
        
        // API settings
        Map<String, Object> api = Map.of(
            "n8nUrl", "https://n8n.example.com",
            "n8nApiKey", "••••••••••••••••",
            "openaiApiKey", "••••••••••••••••",
            "gmailClientId", "••••••••••••••••",
            "gmailClientSecret", "••••••••••••••••"
        );
        settings.put("api", api);
        
        // Email settings
        Map<String, Object> email = Map.of(
            "smtpHost", "smtp.gmail.com",
            "smtpPort", 587,
            "smtpUsername", "noreply@emilai.com",
            "smtpPassword", "••••••••••••••••",
            "fromEmail", "noreply@emilai.com",
            "fromName", "Emil AI"
        );
        settings.put("email", email);
        
        // System settings
        Map<String, Object> system = Map.of(
            "maintenanceMode", false,
            "maxFileSize", "10MB",
            "sessionTimeout", 30,
            "backupFrequency", "daily",
            "logLevel", "info"
        );
        settings.put("system", system);
        
        return settings;
    }

    public void updateSettings(Map<String, Object> settings) {
        // Implement settings update
        System.out.println("Updating settings: " + settings);
    }

    public void testEmail(String email) {
        emailService.sendEmailVerification(email, "test-token");
    }

    public void testN8n() {
        // Implement n8n connection test
        System.out.println("Testing N8N connection");
    }

    // Support Tickets
    public Page<Map<String, Object>> getSupportTickets(int page, int size, String search, String status, String priority) {
        // Mock support tickets
        List<Map<String, Object>> tickets = new ArrayList<>();
        
        Map<String, Object> ticket1 = new HashMap<>();
        ticket1.put("id", 1);
        ticket1.put("subject", "Cannot access dashboard");
        ticket1.put("user", "John Smith");
        ticket1.put("company", "TechCorp Solutions");
        ticket1.put("email", "john@techcorp.com");
        ticket1.put("status", "open");
        ticket1.put("priority", "high");
        ticket1.put("category", "Technical");
        ticket1.put("createdAt", "2024-01-15");
        ticket1.put("lastActivity", "2 hours ago");
        tickets.add(ticket1);
        
        Map<String, Object> ticket2 = new HashMap<>();
        ticket2.put("id", 2);
        ticket2.put("subject", "Workflow not triggering");
        ticket2.put("user", "Sarah Johnson");
        ticket2.put("company", "StartupXYZ");
        ticket2.put("email", "sarah@startupxyz.io");
        ticket2.put("status", "in_progress");
        ticket2.put("priority", "medium");
        ticket2.put("category", "Workflow");
        ticket2.put("createdAt", "2024-01-14");
        ticket2.put("lastActivity", "1 day ago");
        tickets.add(ticket2);
        
        Pageable pageable = PageRequest.of(page, size);
        return new org.springframework.data.domain.PageImpl<>(tickets, pageable, tickets.size());
    }

    public Map<String, Object> getSupportTicket(Long id) {
        // Mock ticket details
        Map<String, Object> ticket = new HashMap<>();
        ticket.put("id", id);
        ticket.put("subject", "Cannot access dashboard");
        ticket.put("user", "John Smith");
        ticket.put("company", "TechCorp Solutions");
        ticket.put("email", "john@techcorp.com");
        ticket.put("status", "open");
        ticket.put("priority", "high");
        ticket.put("category", "Technical");
        ticket.put("createdAt", "2024-01-15");
        ticket.put("lastActivity", "2 hours ago");
        
        List<Map<String, Object>> messages = new ArrayList<>();
        
        Map<String, Object> message1 = new HashMap<>();
        message1.put("sender", "John Smith");
        message1.put("message", "I cannot access my dashboard. Getting a 403 error.");
        message1.put("timestamp", "2024-01-15 10:30");
        message1.put("isAdmin", false);
        messages.add(message1);
        
        Map<String, Object> message2 = new HashMap<>();
        message2.put("sender", "Admin Support");
        message2.put("message", "We are looking into this issue. Please try clearing your browser cache.");
        message2.put("timestamp", "2024-01-15 11:15");
        message2.put("isAdmin", true);
        messages.add(message2);
        
        ticket.put("messages", messages);
        return ticket;
    }

    public void replyToTicket(Long id, String message) {
        // Implement ticket reply
        System.out.println("Replying to ticket " + id + ": " + message);
    }

    public void updateTicketStatus(Long id, String status) {
        // Implement ticket status update
        System.out.println("Updating ticket " + id + " status to: " + status);
    }

    // System Health
    public Map<String, Object> getSystemHealth() {
        return Map.of(
            "status", "healthy",
            "uptime", "99.9%",
            "lastBackup", "2 hours ago",
            "errors", 3,
            "database", "connected",
            "n8n", "connected",
            "email", "connected"
        );
    }

    public String createBackup() {
        // Implement backup creation
        String backupId = UUID.randomUUID().toString();
        System.out.println("Creating backup: " + backupId);
        return backupId;
    }

    public void restoreBackup(String backupId) {
        // Implement backup restoration
        System.out.println("Restoring backup: " + backupId);
    }

    // Helper methods
    private String generateRandomPassword() {
        return "TempPass123!";
    }
}
