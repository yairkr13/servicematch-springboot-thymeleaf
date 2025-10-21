package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;

@Controller
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final ServiceRequestRepository serviceRequestRepository;

    public HealthController(JdbcTemplate jdbcTemplate, 
                           UserRepository userRepository,
                           ServiceRequestRepository serviceRequestRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.serviceRequestRepository = serviceRequestRepository;
    }

    @GetMapping("/health")
    @ResponseBody
    public Map<String, Object> healthCheck() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Check database connection
            Long userCount = userRepository.count();
            Long requestCount = serviceRequestRepository.count();
            
            // Check if is_pro column exists
            boolean isProColumnExists = false;
            try {
                jdbcTemplate.queryForObject("SELECT is_pro FROM users LIMIT 1", Boolean.class);
                isProColumnExists = true;
            } catch (Exception e) {
                // Column doesn't exist
            }
            
            result.put("status", "OK");
            result.put("userCount", userCount);
            result.put("requestCount", requestCount);
            result.put("isProColumnExists", isProColumnExists);
            result.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/health/page")
    public String healthPage(Model model) {
        Map<String, Object> health = healthCheck();
        model.addAttribute("health", health);
        return "debug/health";
    }

    @GetMapping("/test-browse")
    @ResponseBody
    public Map<String, Object> testBrowse() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Test the exact same query that browse uses
            var openRequests = serviceRequestRepository.findAllByStatusOrderByCreatedAtDesc(
                com.yair_omer.ex4.servicematch.model.RequestStatus.OPEN);
            
            result.put("status", "SUCCESS");
            result.put("requestCount", openRequests.size());
            result.put("message", "Browse functionality is working");
            
            // Add details about first request if available
            if (!openRequests.isEmpty()) {
                var firstRequest = openRequests.get(0);
                Map<String, Object> requestDetails = new HashMap<>();
                requestDetails.put("title", firstRequest.getTitle());
                requestDetails.put("category", firstRequest.getCategory() != null ? firstRequest.getCategory().getName() : "NULL");
                requestDetails.put("seeker", firstRequest.getSeeker() != null ? firstRequest.getSeeker().getFirstName() : "NULL");
                result.put("sampleRequest", requestDetails);
            }
            
        } catch (Exception e) {
            result.put("status", "ERROR");
            result.put("error", e.getMessage());
            result.put("message", "Browse functionality is broken");
        }
        
        return result;
    }
}