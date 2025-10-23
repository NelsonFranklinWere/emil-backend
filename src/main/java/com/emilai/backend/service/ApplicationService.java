package com.emilai.backend.service;

import com.emilai.backend.dto.ApplicationDTO;
import com.emilai.backend.dto.ApplicationResultDTO;
import com.emilai.backend.model.Application;
import com.emilai.backend.model.Job;
import com.emilai.backend.repository.ApplicationRepository;
import com.emilai.backend.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Value("${app.file.upload-dir:./uploads}")
    private String uploadDir;

    @Value("${app.file.base-url:http://localhost:8080/files}")
    private String baseUrl;

    /**
     * Create new application with CV file upload
     */
    public ApplicationDTO createApplication(String name, String email, String phone, 
                                          String jobId, String coverLetter, String skills, 
                                          MultipartFile cvFile) throws IOException {
        
        // Validate job exists
        Optional<Job> jobOpt = jobRepository.findById(UUID.fromString(jobId));
        if (jobOpt.isEmpty()) {
            throw new RuntimeException("Job not found: " + jobId);
        }

        // Generate unique application ID
        UUID applicationId = UUID.randomUUID();

        // Store CV file
        String cvUrl = storeCvFile(cvFile, applicationId);

        // Create application entity
        Application application = new Application();
        application.setApplicationId(applicationId);
        application.setJobId(jobId);
        application.setName(name);
        application.setEmail(email);
        application.setPhone(phone);
        application.setCoverLetter(coverLetter);
        application.setSkills(skills);
        application.setCvUrl(cvUrl);
        application.setStatus("PENDING");
        application.setCreatedAt(LocalDateTime.now());
        application.setUpdatedAt(LocalDateTime.now());

        // Save to database
        Application savedApplication = applicationRepository.save(application);

        // Convert to DTO
        return convertToDTO(savedApplication);
    }

    /**
     * Store CV file and return URL
     */
    private String storeCvFile(MultipartFile file, UUID applicationId) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null ? 
            originalFilename.substring(originalFilename.lastIndexOf(".")) : ".pdf";
        String filename = applicationId.toString() + extension;

        // Save file
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return URL
        return baseUrl + "/" + filename;
    }

    /**
     * Get application by ID
     */
    public ApplicationDTO getApplication(String applicationId) {
        Optional<Application> applicationOpt = applicationRepository.findById(UUID.fromString(applicationId));
        if (applicationOpt.isEmpty()) {
            throw new RuntimeException("Application not found: " + applicationId);
        }
        return convertToDTO(applicationOpt.get());
    }

    /**
     * Get applications by job ID
     */
    public List<ApplicationDTO> getApplicationsByJob(String jobId) {
        List<Application> applications = applicationRepository.findByJobId(jobId);
        return applications.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update application result from n8n
     */
    public void updateApplicationResult(String applicationId, ApplicationResultDTO result) {
        Optional<Application> applicationOpt = applicationRepository.findById(UUID.fromString(applicationId));
        if (applicationOpt.isEmpty()) {
            throw new RuntimeException("Application not found: " + applicationId);
        }

        Application application = applicationOpt.get();
        application.setScore(result.getScore());
        application.setStatus(result.getStatus());
        application.setReasons(result.getReasons());
        application.setCalendarId(result.getCalendarId());
        application.setMeetingLink(result.getMeetingLink());
        application.setUpdatedAt(LocalDateTime.now());

        applicationRepository.save(application);
    }

    /**
     * Convert Application entity to DTO
     */
    private ApplicationDTO convertToDTO(Application application) {
        ApplicationDTO dto = new ApplicationDTO();
        dto.setApplicationId(application.getApplicationId());
        dto.setJobId(application.getJobId());
        dto.setName(application.getName());
        dto.setEmail(application.getEmail());
        dto.setPhone(application.getPhone());
        dto.setCoverLetter(application.getCoverLetter());
        dto.setSkills(application.getSkills());
        dto.setCvUrl(application.getCvUrl());
        dto.setStatus(application.getStatus());
        dto.setScore(application.getScore());
        dto.setReasons(application.getReasons());
        dto.setCalendarId(application.getCalendarId());
        dto.setMeetingLink(application.getMeetingLink());
        dto.setCreatedAt(application.getCreatedAt());
        dto.setUpdatedAt(application.getUpdatedAt());
        return dto;
    }
}