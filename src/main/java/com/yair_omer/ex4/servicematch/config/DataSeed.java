package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeed {
    @Bean
    CommandLineRunner seedCategories(CategoryRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                Category a = new Category(); a.setName("Plumbing");
                Category b = new Category(); b.setName("Electricity");
                repo.save(a);
                repo.save(b);
            }
        };
    }
}
