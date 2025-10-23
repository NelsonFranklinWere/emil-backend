package com.emilai.backend.service;

import com.emilai.backend.dto.ApplicationDTO;
import com.emilai.backend.model.Job;
import com.emilai.backend.repository.JobRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.HashMap;
import java.util.Map;

@Service
public class N8nWebhookService {

    @Value("${n8n.webhook.url:https://n8n.example.com/webhook/application-received}")
    private String n8nWebhookUrl;

    @Value("${n8n.webhook.secret:your-secret-token}")
    private String n8nWebhookSecret;

    private final WebClient webClient;
    private final JobRepository jobRepository;

    public N8nWebhookService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
        this.webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Forward application data to n8n webhook for AI processing
     */
    public void forwardToN8n(ApplicationDTO application) {
        try {
            // Prepare payload for n8n
            Map<String, Object> payload = new HashMap<>();
            payload.put("applicationId", application.getApplicationId().toString());
            payload.put("jobId", application.getJobId());
            payload.put("name", application.getName());
            payload.put("email", application.getEmail());
            payload.put("phone", application.getPhone());
            payload.put("skills", application.getSkills());
            payload.put("coverLetter", application.getCoverLetter());
            payload.put("cvUrl", application.getCvUrl());

            // Resolve job-specific webhook if available
            String resolvedWebhookUrl = n8nWebhookUrl;
            String resolvedSecret = n8nWebhookSecret;
            try {
                java.util.UUID jobUuid = java.util.UUID.fromString(application.getJobId());
                java.util.Optional<Job> jobOpt = jobRepository.findById(jobUuid);
                if (jobOpt.isPresent()) {
                    Job job = jobOpt.get();
                    if (job.getWebhookUrl() != null && !job.getWebhookUrl().isBlank()) {
                        resolvedWebhookUrl = job.getWebhookUrl();
                    }
                    if (job.getWebhookSecret() != null && !job.getWebhookSecret().isBlank()) {
                        resolvedSecret = job.getWebhookSecret();
                    }
                }
            } catch (Exception ignored) {}

            // Send to n8n webhook with secret header
            webClient.post()
                    .uri(resolvedWebhookUrl)
                    .header("x-emil-key", resolvedSecret)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            // Log success
            System.out.println("Successfully forwarded application " + application.getApplicationId() + " to n8n");

        } catch (WebClientResponseException e) {
            // Log error but don't fail the application submission
            System.err.println("Failed to forward to n8n: " + e.getMessage());
        } catch (Exception e) {
            // Log error but don't fail the application submission
            System.err.println("Error forwarding to n8n: " + e.getMessage());
        }
    }

    /**
     * Test webhook connectivity
     */
    public boolean testWebhook() {
        try {
            Map<String, Object> testPayload = new HashMap<>();
            testPayload.put("test", true);
            testPayload.put("timestamp", System.currentTimeMillis());

            webClient.post()
                    .uri(n8nWebhookUrl)
                    .header("x-emil-sign", n8nWebhookSecret)
                    .bodyValue(testPayload)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return true;
        } catch (Exception e) {
            System.err.println("Webhook test failed: " + e.getMessage());
            return false;
        }
    }
}

