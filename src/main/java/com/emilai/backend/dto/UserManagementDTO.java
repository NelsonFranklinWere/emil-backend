package com.emilai.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class UserManagementDTO {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String role;
    private String companyName;
    private UUID companyId;
    private Boolean isActive;
    private Boolean emailVerified;
    private LocalDateTime lastLogin;
    private LocalDateTime createdAt;
    private Integer activeTokens;
    private String status;

    // Constructors
    public UserManagementDTO() {}

    public UserManagementDTO(UUID id, String firstName, String lastName, String email, 
                            String role, String companyName, UUID companyId, 
                            Boolean isActive, Boolean emailVerified) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.companyName = companyName;
        this.companyId = companyId;
        this.isActive = isActive;
        this.emailVerified = emailVerified;
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Boolean getEmailVerified() { return emailVerified; }
    public void setEmailVerified(Boolean emailVerified) { this.emailVerified = emailVerified; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getActiveTokens() { return activeTokens; }
    public void setActiveTokens(Integer activeTokens) { this.activeTokens = activeTokens; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
