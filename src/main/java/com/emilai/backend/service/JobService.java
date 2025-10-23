package com.emilai.backend.service;

import com.emilai.backend.dto.JobDTO;
import com.emilai.backend.model.Company;
import com.emilai.backend.model.Job;
import com.emilai.backend.repository.CompanyRepository;
import com.emilai.backend.repository.JobRepository;
import com.emilai.backend.security.UserPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final N8nWorkflowService n8nWorkflowService;

    public JobService(JobRepository jobRepository, CompanyRepository companyRepository, N8nWorkflowService n8nWorkflowService) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
        this.n8nWorkflowService = n8nWorkflowService;
    }

    public JobDTO createJob(JobDTO jobDTO) {
        Company company = getCurrentCompany();

        Job job = new Job();
        job.setTitle(jobDTO.getTitle());
        job.setDescription(jobDTO.getDescription());
        job.setRequirements(jobDTO.getRequirements());
        job.setDeadline(jobDTO.getDeadline());
        job.setStatus(Job.JobStatus.ACTIVE);
        job.setCompany(company);
        job.setCreatedAt(LocalDateTime.now());

        // HR/n8n fields
        job.setApplicationMode(jobDTO.getApplicationMode());
        job.setApplicationEmail(jobDTO.getApplicationEmail());
        if (jobDTO.getReportEmails() != null && !jobDTO.getReportEmails().isEmpty()) {
            job.setReportEmails(String.join(",", jobDTO.getReportEmails()));
        }
        job.setInterviewTime(jobDTO.getInterviewTime());
        job.setInterviewLink(jobDTO.getInterviewLink());

        job = jobRepository.save(job);

        // For link mode, generate apply URL and create per-job n8n workflow/webhook
        if ("link".equalsIgnoreCase(job.getApplicationMode())) {
            String applicationUrl = "/applications/apply/" + job.getId();
            job.setApplicationUrl(applicationUrl);

            // create workflow in n8n and store webhook data
            N8nWorkflowService.WorkflowInfo wf = n8nWorkflowService.createJobWorkflow(job);
            job.setN8nWorkflowId(wf.workflowId);
            job.setWebhookUrl(wf.webhookUrl);
            job.setWebhookSecret(wf.secret);

            job = jobRepository.save(job);
        }

        return mapToJobDTO(job);
    }

    public List<JobDTO> getCompanyJobs() {
        Company company = getCurrentCompany();
        return jobRepository.findByCompanyOrderByCreatedAtDesc(company)
                .stream()
                .map(this::mapToJobDTO)
                .collect(Collectors.toList());
    }

    public JobDTO getJob(UUID id) {
        Company company = getCurrentCompany();
        Job job = jobRepository.findByIdAndCompany(id, company)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        return mapToJobDTO(job);
    }

    public List<JobDTO> getPublicJobs() {
        return jobRepository.findAllActiveJobs()
                .stream()
                .map(this::mapToJobDTO)
                .collect(Collectors.toList());
    }

    // FIXED: Proper getCurrentCompany implementation
    private Company getCurrentCompany() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) principal;
            return companyRepository.findById(userPrincipal.getId())
                    .orElseThrow(() -> new RuntimeException("Company not found"));
        } else {
            throw new RuntimeException("User not authenticated");
        }
    }

    private JobDTO mapToJobDTO(Job job) {
        JobDTO dto = new JobDTO();
        dto.setId(job.getId());
        dto.setTitle(job.getTitle());
        dto.setDescription(job.getDescription());
        dto.setRequirements(job.getRequirements());
        dto.setDeadline(job.getDeadline());
        dto.setStatus(job.getStatus());
        dto.setCreatedAt(job.getCreatedAt());
        dto.setCompanyId(job.getCompany().getId());
        dto.setCompanyName(job.getCompany().getName());
        dto.setApplicationMode(job.getApplicationMode());
        dto.setApplicationEmail(job.getApplicationEmail());
        if (job.getReportEmails() != null && !job.getReportEmails().isBlank()) {
            dto.setReportEmails(java.util.Arrays.stream(job.getReportEmails().split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
        }
        dto.setInterviewTime(job.getInterviewTime());
        dto.setInterviewLink(job.getInterviewLink());
        dto.setApplicationUrl(job.getApplicationUrl());
        dto.setWebhookUrl(job.getWebhookUrl());
        dto.setN8nWorkflowId(job.getN8nWorkflowId());
        return dto;
    }

    private void notifyN8nWebhook(Job job) {
        String webhook = System.getenv("N8N_WEBHOOK_URL");
        if (webhook == null || webhook.isBlank()) return;
        try {
            var payload = new java.util.HashMap<String, Object>();
            payload.put("jobId", job.getId().toString());
            payload.put("companyId", job.getCompany().getId().toString());
            payload.put("companyName", job.getCompany().getName());
            payload.put("title", job.getTitle());
            payload.put("applicationMode", job.getApplicationMode());
            payload.put("applicationEmail", job.getApplicationEmail());
            payload.put("reportEmails", job.getReportEmails());
            payload.put("deadline", job.getDeadline() != null ? job.getDeadline().toString() : null);
            payload.put("interviewTime", job.getInterviewTime() != null ? job.getInterviewTime().toString() : null);
            payload.put("interviewLink", job.getInterviewLink());
            payload.put("applicationUrl", job.getApplicationUrl());

            var client = java.net.http.HttpClient.newHttpClient();
            var body = java.net.http.HttpRequest.BodyPublishers.ofString(
                    new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(payload)
            );
            var req = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create(webhook))
                    .header("Content-Type", "application/json")
                    .POST(body)
                    .build();
            client.sendAsync(req, java.net.http.HttpResponse.BodyHandlers.discarding());
        } catch (Exception ignored) {}
    }
}