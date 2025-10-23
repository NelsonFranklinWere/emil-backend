package com.emilai.backend.controller;

import com.emilai.backend.service.N8nWebhookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class TestController {
    
    @Autowired
    private N8nWebhookService n8nWebhookService;
    
    @GetMapping("/hello")
    public String hello() {
        return "Hello from Emil AI Backend!";
    }
    
    @GetMapping("/n8n")
    public Map<String, Object> testN8n() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "testing");
        result.put("timestamp", System.currentTimeMillis());
        
        boolean webhookTest = n8nWebhookService.testWebhook();
        result.put("webhookTest", webhookTest);
        result.put("message", webhookTest ? "N8n webhook test successful" : "N8n webhook test failed");
        
        return result;
    }
}

