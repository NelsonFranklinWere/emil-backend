package com.emilai.backend.controller;

import com.emilai.backend.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<Map<String, Object>> getJobReport(@PathVariable UUID jobId) {
        Map<String, Object> report = reportService.getJobReport(jobId);
        return ResponseEntity.ok(report);
    }
}