package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(200) // Run after DataInitializer
public class PasswordHashUpdater implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordHashUpdater(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            int updatedPasswords = 0;
            
            // Update admin password
            if (updateUserPassword("admin@servicematch.com", passwordEncoder.encode("admin123"))) {
                updatedPasswords++;
            }

            // Update seeker passwords
            String seekerHash = passwordEncoder.encode("password123");
            if (updateUserPassword("john.seeker@email.com", seekerHash)) updatedPasswords++;
            if (updateUserPassword("sarah.client@email.com", seekerHash)) updatedPasswords++;
            if (updateUserPassword("mike.buyer@email.com", seekerHash)) updatedPasswords++;

            // Update provider passwords
            String providerHash = passwordEncoder.encode("password123");
            if (updateUserPassword("alice.dev@email.com", providerHash)) updatedPasswords++;
            if (updateUserPassword("bob.designer@email.com", providerHash)) updatedPasswords++;
            if (updateUserPassword("emma.writer@email.com", providerHash)) updatedPasswords++;

            if (updatedPasswords > 0) {
                System.out.println("✓ Updated " + updatedPasswords + " user passwords");
            }
        } catch (Exception e) {
            System.err.println("✗ Error updating password hashes: " + e.getMessage());
            throw e;
        }
    }
    
    private boolean updateUserPassword(String email, String hashedPassword) {
        return userRepository.findByEmailIgnoreCase(email).map(user -> {
            if ("PLACEHOLDER".equals(user.getPassword())) {
                user.setPassword(hashedPassword);
                userRepository.save(user);
                return true;
            }
            return false;
        }).orElse(false);
    }
}