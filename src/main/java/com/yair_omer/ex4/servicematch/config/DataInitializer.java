package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seed(UserRepository users,
                           CategoryRepository cats,
                           ServiceRequestRepository requests,
                           ProposalRepository proposals,
                           PasswordEncoder enc) {
        return args -> {
            upsertUser(users, enc, "admin",     "123123", "ADMIN");
            upsertUser(users, enc, "seeker1",   "123123", "SEEKER");
            upsertUser(users, enc, "provider1", "123123", "PROVIDER");

            Category plumbing = upsertCategory(cats, "Plumbing");
            Category electrician = upsertCategory(cats, "Electrician");
            upsertCategory(cats, "Cleaning");
            upsertCategory(cats, "IT Support");

            // מביאים את המשתמשים ששמנו
            User seeker = users.findByUsername("seeker1").orElseThrow();
            User provider = users.findByUsername("provider1").orElseThrow();

            // אם אין עדיין בקשות – ניצור 2 בקשות של seeker1
            if (requests.count() == 0) {
                ServiceRequest r1 = new ServiceRequest();
                r1.setTitle("Fix kitchen sink leak");
                r1.setDescription("Water dripping under the sink. Need quick fix today.");
                r1.setCategory(plumbing);
                r1.setSeeker(seeker);
                r1.setStatus(RequestStatus.OPEN);
                requests.save(r1);

                ServiceRequest r2 = new ServiceRequest();
                r2.setTitle("Install ceiling lights");
                r2.setDescription("Need to install 4 LED ceiling lights in living room.");
                r2.setCategory(electrician);
                r2.setSeeker(seeker);
                r2.setStatus(RequestStatus.OPEN);
                requests.save(r2);

                // ההצעה הראשונה – מ-provider1 על r1
                Proposal p = new Proposal();
                p.setServiceRequest(r1);
                p.setProvider(provider);
                p.setPrice(new BigDecimal("350.00"));
                p.setMessage("Available today afternoon, includes parts.");
                p.setStatus(ProposalStatus.PENDING);
                proposals.save(p);
            }
        };
    }

    private void upsertUser(UserRepository users, PasswordEncoder enc,
                            String username, String raw, String role) {
        users.findByUsername(username).ifPresentOrElse(u -> {
            if (!enc.matches(raw, u.getPassword()) || !role.equals(u.getRole())) {
                u.setPassword(enc.encode(raw));
                u.setRole(role);
                users.save(u);
            }
        }, () -> {
            User u = new User();
            u.setUsername(username);
            u.setPassword(enc.encode(raw));
            u.setRole(role);
            users.save(u);
        });
    }

    private Category upsertCategory(CategoryRepository cats, String name) {
        Optional<Category> existing = cats.findByNameIgnoreCase(name);
        if (existing.isPresent()) return existing.get();
        Category c = new Category();
        c.setName(name);
        return cats.save(c);
    }
}
