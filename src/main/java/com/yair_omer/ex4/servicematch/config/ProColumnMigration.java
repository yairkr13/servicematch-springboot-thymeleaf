package com.yair_omer.ex4.servicematch.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(50) // Run very early, before any other database operations
public class ProColumnMigration implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public ProColumnMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            // Wait a bit for tables to be created by Hibernate
            Thread.sleep(2000);
            
            // Check if users table exists first
            try {
                jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
            } catch (Exception e) {
                return; // Skip if table doesn't exist yet
            }
            
            // Check if column already exists
            boolean columnExists = false;
            try {
                jdbcTemplate.queryForObject("SELECT is_pro FROM users LIMIT 1", Boolean.class);
                columnExists = true;
            } catch (Exception e) {
                // Column doesn't exist, need to add it
            }
            
            if (!columnExists) {
                try {
                    jdbcTemplate.execute("ALTER TABLE users ADD COLUMN is_pro BOOLEAN NOT NULL DEFAULT FALSE");
                    System.out.println("✓ Added 'is_pro' column to users table");
                } catch (Exception e) {
                    // Try alternative approach - column might already exist
                    try {
                        jdbcTemplate.execute("ALTER TABLE users ADD is_pro BOOLEAN DEFAULT FALSE");
                    } catch (Exception e2) {
                        // Column likely already exists, ignore
                    }
                }
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            // Silently continue - this is not critical for application startup
        }
    }
}