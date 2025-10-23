package com.emilai.backend.service;

import com.emilai.backend.model.Job;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class N8nWorkflowService {

    @Value("${n8n.base.url:https://n8n.example.com}")
    private String n8nBaseUrl;

    @Value("${n8n.api.key:changeme}")
    private String n8nApiKey;

    @Value("${n8n.webhook.domain:https://n8n.example.com}")
    private String n8nWebhookDomain;

    private final WebClient client = WebClient.builder()
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build();

    public static class WorkflowInfo {
        public final String workflowId;
        public final String webhookUrl;
        public final String secret;

        public WorkflowInfo(String workflowId, String webhookUrl, String secret) {
            this.workflowId = workflowId;
            this.webhookUrl = webhookUrl;
            this.secret = secret;
        }
    }

    public WorkflowInfo createJobWorkflow(Job job) {
        String secret = UUID.randomUUID().toString();

        Map<String, Object> body = new HashMap<>();
        body.put("name", "Job " + job.getId() + " Workflow");
        body.put("active", true);
        // Minimal skeleton; in real setup, supply nodes and connections from a template
        body.put("nodes", java.util.List.of());
        body.put("connections", new HashMap<>());

        String workflowId = client.post()
                .uri(n8nBaseUrl + "/rest/workflows")
                .header("Authorization", "Bearer " + n8nApiKey)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .map(res -> String.valueOf(res.get("id")))
                .block();

        String webhookUrl = n8nWebhookDomain + "/webhook/job-" + job.getId();
        return new WorkflowInfo(workflowId, webhookUrl, secret);
    }

    public void deactivateWorkflow(String workflowId) {
        Map<String, Object> patch = new HashMap<>();
        patch.put("active", false);
        client.patch()
                .uri(n8nBaseUrl + "/rest/workflows/" + workflowId)
                .header("Authorization", "Bearer " + n8nApiKey)
                .bodyValue(patch)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}


