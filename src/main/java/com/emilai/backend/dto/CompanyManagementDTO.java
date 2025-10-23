package com.emilai.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class CompanyManagementDTO {
    private UUID id;
    private String name;
    private String domain;
    private String email;
    private Boolean isActive;
    private Boolean isVerified;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private String subscriptionPlan;
    private Integer hrManagersCount;
    private Integer totalJobs;
    private Integer totalApplications;
    private String status;

    // Constructors
    public CompanyManagementDTO() {}

    public CompanyManagementDTO(UUID id, String name, String domain, String email, 
                               Boolean isActive, Boolean isVerified, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.domain = domain;
        this.email = email;
        this.isActive = isActive;
        this.isVerified = isVerified;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Boolean getIsVerified() { return isVerified; }
    public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public String getSubscriptionPlan() { return subscriptionPlan; }
    public void setSubscriptionPlan(String subscriptionPlan) { this.subscriptionPlan = subscriptionPlan; }

    public Integer getHrManagersCount() { return hrManagersCount; }
    public void setHrManagersCount(Integer hrManagersCount) { this.hrManagersCount = hrManagersCount; }

    public Integer getTotalJobs() { return totalJobs; }
    public void setTotalJobs(Integer totalJobs) { this.totalJobs = totalJobs; }

    public Integer getTotalApplications() { return totalApplications; }
    public void setTotalApplications(Integer totalApplications) { this.totalApplications = totalApplications; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
