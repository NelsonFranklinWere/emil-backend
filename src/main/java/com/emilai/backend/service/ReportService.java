package com.emilai.backend.service;

import com.emilai.backend.model.Application;
import com.emilai.backend.model.Company;
import com.emilai.backend.model.Job;
import com.emilai.backend.repository.ApplicationRepository;
import com.emilai.backend.repository.CompanyRepository;
import com.emilai.backend.repository.JobRepository;
import com.emilai.backend.security.UserPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final CompanyRepository companyRepository;

    public ReportService(JobRepository jobRepository, ApplicationRepository applicationRepository,
                         CompanyRepository companyRepository) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.companyRepository = companyRepository;
    }

    public Map<String, Object> getJobReport(UUID jobId) {
        Company company = getCurrentCompany();
        Job job = jobRepository.findByIdAndCompany(jobId, company)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        long totalApplications = applicationRepository.countByJobId(job.getId().toString());
        long pendingApplications = applicationRepository.countByJobIdAndStatus(job.getId().toString(), "PENDING");

        Map<String, Object> report = new HashMap<>();
        report.put("jobId", job.getId());
        report.put("jobTitle", job.getTitle());
        report.put("totalApplications", totalApplications);
        report.put("pendingApplications", pendingApplications);
        report.put("aiScoreAverage", calculateAverageScore(job));
        report.put("statusBreakdown", getStatusBreakdown(job));

        // Placeholder for future AI integration
        report.put("aiInsights", "AI scoring and insights will be available soon");

        return report;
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

    private Double calculateAverageScore(Job job) {
        List<Application> applications = applicationRepository.findByJobId(job.getId().toString());
        return applications.stream()
                .filter(app -> app.getScore() != null)
                .mapToInt(Application::getScore)
                .average()
                .orElse(0.0);
    }

    private Map<String, Long> getStatusBreakdown(Job job) {
        List<Application> applications = applicationRepository.findByJobId(job.getId().toString());
        return applications.stream()
                .collect(Collectors.groupingBy(
                        Application::getStatus,
                        Collectors.counting()
                ));
    }
}