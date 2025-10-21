package com.yair_omer.ex4.servicematch.controller.api;

import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class BanCheckController {

    private final UserRepository userRepository;

    public BanCheckController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/check-ban-status")
    public ResponseEntity<?> checkBanStatus(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.ok(Map.of("banned", false));
        }

        try {
            String userEmail = auth.getName();
            var user = userRepository.findByEmailIgnoreCase(userEmail);
            
            if (user.isPresent() && user.get().getBanned() != null && user.get().getBanned()) {
                return ResponseEntity.status(403).body(Map.of(
                    "banned", true,
                    "message", "Your account has been banned. Please log in again."
                ));
            }
            
            return ResponseEntity.ok(Map.of("banned", false));
        } catch (Exception e) {
            System.err.println("Error checking ban status: " + e.getMessage());
            return ResponseEntity.ok(Map.of("banned", false));
        }
    }
}