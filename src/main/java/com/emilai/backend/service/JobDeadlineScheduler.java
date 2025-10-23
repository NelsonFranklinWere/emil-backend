package com.emilai.backend.service;

import com.emilai.backend.model.Job;
import com.emilai.backend.repository.JobRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JobDeadlineScheduler {

    private final JobRepository jobRepository;
    private final N8nWorkflowService n8nWorkflowService;

    public JobDeadlineScheduler(JobRepository jobRepository, N8nWorkflowService n8nWorkflowService) {
        this.jobRepository = jobRepository;
        this.n8nWorkflowService = n8nWorkflowService;
    }

    // Run every 10 minutes
    @Scheduled(fixedDelay = 600000)
    public void deactivateExpiredWorkflows() {
        List<Job> expired = jobRepository.findExpiredActiveJobs();
        for (Job job : expired) {
            try {
                if (job.getN8nWorkflowId() != null && !job.getN8nWorkflowId().isBlank()) {
                    n8nWorkflowService.deactivateWorkflow(job.getN8nWorkflowId());
                }
                job.setStatus(Job.JobStatus.INACTIVE);
                jobRepository.save(job);
            } catch (Exception ignored) {}
        }
    }
}


