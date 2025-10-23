package com.emilai.backend.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AdminDashboardStatsDTO {
    private Long totalCompanies;
    private Long activeUsers;
    private Long totalJobs;
    private Long applicationsToday;
    private Double aiSuccessRate;
    private Integer failedAutomations;
    private Integer activeWorkflows;
    private List<Map<String, Object>> recentActivity;
    private Map<String, Object> systemHealth;

    // Constructors
    public AdminDashboardStatsDTO() {}

    public AdminDashboardStatsDTO(Long totalCompanies, Long activeUsers, Long totalJobs, 
                                Long applicationsToday, Double aiSuccessRate, 
                                Integer failedAutomations, Integer activeWorkflows) {
        this.totalCompanies = totalCompanies;
        this.activeUsers = activeUsers;
        this.totalJobs = totalJobs;
        this.applicationsToday = applicationsToday;
        this.aiSuccessRate = aiSuccessRate;
        this.failedAutomations = failedAutomations;
        this.activeWorkflows = activeWorkflows;
    }

    // Getters and Setters
    public Long getTotalCompanies() { return totalCompanies; }
    public void setTotalCompanies(Long totalCompanies) { this.totalCompanies = totalCompanies; }

    public Long getActiveUsers() { return activeUsers; }
    public void setActiveUsers(Long activeUsers) { this.activeUsers = activeUsers; }

    public Long getTotalJobs() { return totalJobs; }
    public void setTotalJobs(Long totalJobs) { this.totalJobs = totalJobs; }

    public Long getApplicationsToday() { return applicationsToday; }
    public void setApplicationsToday(Long applicationsToday) { this.applicationsToday = applicationsToday; }

    public Double getAiSuccessRate() { return aiSuccessRate; }
    public void setAiSuccessRate(Double aiSuccessRate) { this.aiSuccessRate = aiSuccessRate; }

    public Integer getFailedAutomations() { return failedAutomations; }
    public void setFailedAutomations(Integer failedAutomations) { this.failedAutomations = failedAutomations; }

    public Integer getActiveWorkflows() { return activeWorkflows; }
    public void setActiveWorkflows(Integer activeWorkflows) { this.activeWorkflows = activeWorkflows; }

    public List<Map<String, Object>> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<Map<String, Object>> recentActivity) { this.recentActivity = recentActivity; }

    public Map<String, Object> getSystemHealth() { return systemHealth; }
    public void setSystemHealth(Map<String, Object> systemHealth) { this.systemHealth = systemHealth; }
}
