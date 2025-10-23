package com.emilai.backend.controller;

import com.emilai.backend.dto.ApplicationDTO;
import com.emilai.backend.dto.ApplicationResultDTO;
import com.emilai.backend.service.ApplicationService;
import com.emilai.backend.service.N8nWebhookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private N8nWebhookService n8nWebhookService;

    /**
     * Submit application with CV file upload
     * Accepts multipart/form-data with fields: name, email, phone, jobId, coverLetter, skills, cv
     */
    @PostMapping("/apply")
    public ResponseEntity<ApplicationDTO> submitApplication(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("jobId") String jobId,
            @RequestParam(value = "coverLetter", required = false) String coverLetter,
            @RequestParam(value = "skills", required = false) String skills,
            @RequestParam("cv") MultipartFile cvFile) {

        try {
            // Validate required fields
            if (name == null || name.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            if (jobId == null || jobId.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            if (cvFile == null || cvFile.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Create application record and store CV
            ApplicationDTO application = applicationService.createApplication(
                name, email, phone, jobId, coverLetter, skills, cvFile);

            // Forward to n8n webhook immediately
            n8nWebhookService.forwardToN8n(application);

            return ResponseEntity.ok(application);

        } catch (Exception e) {
            // Log error and return 500
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Get application by ID
     */
    @GetMapping("/{applicationId}")
    public ResponseEntity<ApplicationDTO> getApplication(@PathVariable String applicationId) {
        try {
            ApplicationDTO application = applicationService.getApplication(applicationId);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get all applications for a job
     */
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<ApplicationDTO>> getApplicationsByJob(@PathVariable String jobId) {
        try {
            List<ApplicationDTO> applications = applicationService.getApplicationsByJob(jobId);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * n8n webhook endpoint - receives AI analysis results
     */
    @PostMapping("/{applicationId}/result")
    public ResponseEntity<String> updateApplicationResult(
            @PathVariable String applicationId,
            @RequestBody ApplicationResultDTO result) {

        try {
            applicationService.updateApplicationResult(applicationId, result);
            return ResponseEntity.ok("Result updated successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Public endpoint for job application (no auth required)
     */
    @PostMapping("/public/apply")
    public ResponseEntity<ApplicationDTO> submitPublicApplication(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam("jobId") String jobId,
            @RequestParam(value = "coverLetter", required = false) String coverLetter,
            @RequestParam(value = "skills", required = false) String skills,
            @RequestParam("cv") MultipartFile cvFile) {

        return submitApplication(name, email, phone, jobId, coverLetter, skills, cvFile);
    }
}