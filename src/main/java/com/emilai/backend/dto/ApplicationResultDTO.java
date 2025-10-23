package com.emilai.backend.dto;

public class ApplicationResultDTO {
    private Integer score;
    private String status; // SHORTLISTED, FLAGGED, REJECTED
    private String reasons;
    private String calendarId;
    private String meetingLink;

    // Constructors
    public ApplicationResultDTO() {}

    public ApplicationResultDTO(Integer score, String status, String reasons) {
        this.score = score;
        this.status = status;
        this.reasons = reasons;
    }

    // Getters and Setters
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReasons() { return reasons; }
    public void setReasons(String reasons) { this.reasons = reasons; }

    public String getCalendarId() { return calendarId; }
    public void setCalendarId(String calendarId) { this.calendarId = calendarId; }

    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }
}

