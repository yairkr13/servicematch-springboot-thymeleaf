package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(300) // Run after all other initializers
public class StartupVerification implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final ServiceRequestRepository serviceRequestRepository;

    public StartupVerification(JdbcTemplate jdbcTemplate, 
                              UserRepository userRepository,
                              ServiceRequestRepository serviceRequestRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepository = userRepository;
        this.serviceRequestRepository = serviceRequestRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            // Quick verification of critical components
            Long userCount = userRepository.count();
            Integer proUsers = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE is_pro = TRUE", Integer.class);
            var openRequests = serviceRequestRepository.findAllByStatusOrderByCreatedAtDesc(RequestStatus.OPEN);
            
            System.out.println("✓ Application ready - " + userCount + " users, " + openRequests.size() + " open requests");
            System.out.println("🚀 Launch at: http://localhost:8080");
            
        } catch (Exception e) {
            System.err.println("✗ Startup verification failed: " + e.getMessage());
            // Don't throw - let application start anyway for debugging
        }
    }
}