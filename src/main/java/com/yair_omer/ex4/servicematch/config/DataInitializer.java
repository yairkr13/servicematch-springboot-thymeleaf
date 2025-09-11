package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seed(UserRepository users, CategoryRepository cats, PasswordEncoder enc) {
        return args -> {
            upsertUser(users, enc, "admin",     "123123", "ADMIN");
            upsertUser(users, enc, "seeker1",   "123123", "SEEKER");
            upsertUser(users, enc, "provider1", "123123", "PROVIDER");

            seedCategory(cats, "Plumbing");
            seedCategory(cats, "Electrician");
            seedCategory(cats, "Cleaning");
            seedCategory(cats, "IT Support");
        };
    }

    private void upsertUser(UserRepository users, PasswordEncoder enc,
                            String username, String raw, String role) {
        users.findByUsername(username).ifPresentOrElse(u -> {
            // אם ה-hash לא תואם ל-raw – נעדכן כדי לסנכרן
            if (!enc.matches(raw, u.getPassword())) {
                u.setPassword(enc.encode(raw));
                u.setRole(role); // נוודא גם role נכון
                users.save(u);
                System.out.println("Updated password for existing user: " + username);
            }
        }, () -> {
            User u = new User();
            u.setUsername(username);
            u.setPassword(enc.encode(raw));
            u.setRole(role);
            users.save(u);
            System.out.println("Seeded user: " + username);
        });
    }

    private void seedCategory(CategoryRepository cats, String name) {
        cats.findByNameIgnoreCase(name).ifPresentOrElse(c -> {}, () -> {
            Category c = new Category();
            c.setName(name);
            cats.save(c);
        });
    }

    @Bean CommandLineRunner chk(UserRepository r, PasswordEncoder enc){
        return a -> r.findByUsername("admin")
                .ifPresent(u -> System.out.println("admin matches 123123? " + enc.matches("123123", u.getPassword())));
    }
}
