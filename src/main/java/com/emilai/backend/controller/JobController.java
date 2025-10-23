package com.emilai.backend.controller;

import com.emilai.backend.dto.JobDTO;
import com.emilai.backend.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @PostMapping
    public ResponseEntity<JobDTO> createJob(@RequestBody JobDTO jobDTO) {
        JobDTO createdJob = jobService.createJob(jobDTO);
        return ResponseEntity.ok(createdJob);
    }

    @GetMapping
    public ResponseEntity<List<JobDTO>> getCompanyJobs() {
        List<JobDTO> jobs = jobService.getCompanyJobs();
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobDTO> getJob(@PathVariable UUID id) {
        JobDTO job = jobService.getJob(id);
        return ResponseEntity.ok(job);
    }

    @GetMapping("/public")
    public ResponseEntity<List<JobDTO>> getPublicJobs() {
        List<JobDTO> jobs = jobService.getPublicJobs();
        return ResponseEntity.ok(jobs);
    }
}