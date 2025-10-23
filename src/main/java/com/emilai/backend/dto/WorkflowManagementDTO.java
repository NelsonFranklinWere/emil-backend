package com.emilai.backend.dto;

import java.time.LocalDateTime;

public class WorkflowManagementDTO {
    private String id;
    private String name;
    private String jobId;
    private String companyName;
    private String status;
    private Integer executions;
    private String lastRun;
    private Double successRate;
    private Integer errorCount;
    private String nextRun;
    private String webhookUrl;
    private LocalDateTime createdAt;
    private String lastRunStatus;
    private String errorMessage;

    // Constructors
    public WorkflowManagementDTO() {}

    public WorkflowManagementDTO(String id, String name, String jobId, String companyName, 
                               String status, Integer executions, String lastRun, 
                               Double successRate, Integer errorCount) {
        this.id = id;
        this.name = name;
        this.jobId = jobId;
        this.companyName = companyName;
        this.status = status;
        this.executions = executions;
        this.lastRun = lastRun;
        this.successRate = successRate;
        this.errorCount = errorCount;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getExecutions() { return executions; }
    public void setExecutions(Integer executions) { this.executions = executions; }

    public String getLastRun() { return lastRun; }
    public void setLastRun(String lastRun) { this.lastRun = lastRun; }

    public Double getSuccessRate() { return successRate; }
    public void setSuccessRate(Double successRate) { this.successRate = successRate; }

    public Integer getErrorCount() { return errorCount; }
    public void setErrorCount(Integer errorCount) { this.errorCount = errorCount; }

    public String getNextRun() { return nextRun; }
    public void setNextRun(String nextRun) { this.nextRun = nextRun; }

    public String getWebhookUrl() { return webhookUrl; }
    public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getLastRunStatus() { return lastRunStatus; }
    public void setLastRunStatus(String lastRunStatus) { this.lastRunStatus = lastRunStatus; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
