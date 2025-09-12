package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    ApplicationRunner seed(UserRepository users,
                           CategoryRepository cats,
                           ServiceRequestRepository requests,
                           ProposalRepository proposals,
                           PasswordEncoder enc) {

        return args -> {
            // 1) Users — אימייל הוא שם המשתמש
            upsertUser(users, enc, "admin@example.com",     "123123", "ADMIN",    "Admin",    "User");
            upsertUser(users, enc, "seeker@example.com",   "123123", "SEEKER",   "Seeker",   "One");
            upsertUser(users, enc, "provider@example.com", "123123", "PROVIDER", "Provider", "One");

            // 2) Categories
            Category plumbing    = upsertCategory(cats, "Plumbing");
            Category electrician = upsertCategory(cats, "Electrician");
            upsertCategory(cats, "Cleaning");
            upsertCategory(cats, "IT Support");

            // 3) Load users לפי email
            User seeker   = users.findByEmailIgnoreCase("seeker@example.com").orElseThrow();
            User provider = users.findByEmailIgnoreCase("provider@example.com").orElseThrow();

            // 4) Sample requests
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

                // Sample proposal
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

    /* ===== helpers ===== */

    private void upsertUser(UserRepository users,
                            PasswordEncoder enc,
                            String emailRaw,
                            String rawPassword,
                            String role,
                            String firstName,
                            String lastName) {

        final String email = emailRaw.trim().toLowerCase();

        users.findByEmailIgnoreCase(email).ifPresentOrElse(u -> {
            // קיים: ודא שכל השדות מעודכנים
            u.setEmail(email);
            u.setFirstName(firstName);
            u.setLastName(lastName);
            u.setRole(role);
            u.setPassword(enc.encode(rawPassword));
            users.save(u);
        }, () -> {
            // חדש
            User u = new User();
            u.setEmail(email);
            u.setFirstName(firstName);
            u.setLastName(lastName);
            u.setRole(role);
            u.setPassword(enc.encode(rawPassword));
            users.save(u);
        });
    }

    private Category upsertCategory(CategoryRepository cats, String name) {
        return cats.findByNameIgnoreCase(name).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            return cats.save(c);
        });
    }
}
