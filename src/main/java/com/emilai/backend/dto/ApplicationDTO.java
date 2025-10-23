package com.emilai.backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class ApplicationDTO {
    private UUID applicationId;
    private String jobId;
    private String name;
    private String email;
    private String phone;
    private String coverLetter;
    private String skills;
    private String cvUrl;
    private String status; // PENDING, SHORTLISTED, FLAGGED, REJECTED, ERROR
    private Integer score;
    private String reasons;
    private String calendarId;
    private String meetingLink;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public ApplicationDTO() {}

    public ApplicationDTO(UUID applicationId, String jobId, String name, String email, 
                         String phone, String coverLetter, String skills, String cvUrl) {
        this.applicationId = applicationId;
        this.jobId = jobId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.coverLetter = coverLetter;
        this.skills = skills;
        this.cvUrl = cvUrl;
        this.status = "PENDING";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public UUID getApplicationId() { return applicationId; }
    public void setApplicationId(UUID applicationId) { this.applicationId = applicationId; }

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getCoverLetter() { return coverLetter; }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getCvUrl() { return cvUrl; }
    public void setCvUrl(String cvUrl) { this.cvUrl = cvUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getReasons() { return reasons; }
    public void setReasons(String reasons) { this.reasons = reasons; }

    public String getCalendarId() { return calendarId; }
    public void setCalendarId(String calendarId) { this.calendarId = calendarId; }

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}