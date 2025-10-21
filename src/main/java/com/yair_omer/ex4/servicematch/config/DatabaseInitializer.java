package com.yair_omer.ex4.servicematch.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// @Component - Disabled in favor of DataInitializer
@Order(200) // Run after Hibernate creates tables
public class DatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Initializing database data from ex4.sql...");
        
        try {
            // Wait for tables to be created by Hibernate and check if data already exists
            int retries = 5;
            boolean tablesReady = false;
            
            while (retries > 0 && !tablesReady) {
                try {
                    Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);
                    if (userCount != null && userCount > 0) {
                        System.out.println("⚠ Database already contains data (" + userCount + " users). Skipping initialization.");
                        return;
                    }
                    tablesReady = true;
                    System.out.println("✓ Tables are ready, proceeding with data initialization...");
                } catch (Exception e) {
                    retries--;
                    if (retries > 0) {
                        System.out.println("⚠ Tables not ready yet, waiting... (" + retries + " retries left)");
                        Thread.sleep(1000); // Wait 1 second
                    } else {
                        System.out.println("✗ Tables still not ready after retries, skipping initialization");
                        return;
                    }
                }
            }
            
            System.out.println("Starting to process SQL file...");
            
            // Read the ex4.sql file from project root
            Path sqlFile = Paths.get("ex4.sql");
            if (!Files.exists(sqlFile)) {
                System.err.println("⚠ ex4.sql file not found in project root");
                return;
            }

            String sqlContent = Files.readString(sqlFile);
            
            // Clean up the SQL content and split properly
            String[] lines = sqlContent.split("\n");
            StringBuilder currentStatement = new StringBuilder();
            int executedStatements = 0;
            
            for (String line : lines) {
                String trimmedLine = line.trim();
                
                // Skip empty lines and comments
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("--")) {
                    continue;
                }
                
                // Skip DDL commands since Hibernate handles table creation
                if (trimmedLine.startsWith("DROP DATABASE") || 
                    trimmedLine.startsWith("CREATE DATABASE") || 
                    trimmedLine.startsWith("USE ") ||
                    trimmedLine.startsWith("CREATE TABLE") ||
                    trimmedLine.startsWith("DROP TABLE")) {
                    continue;
                }
                
                // Process all statements except DDL (table creation)
                if (!trimmedLine.startsWith("CREATE TABLE") &&
                    !trimmedLine.startsWith("DROP TABLE") &&
                    !trimmedLine.startsWith("ALTER TABLE")) {
                    
                    currentStatement.append(line).append("\n");
                    
                    // If line ends with semicolon, execute the statement
                    if (trimmedLine.endsWith(";")) {
                        String statement = currentStatement.toString().trim();
                        if (!statement.isEmpty()) {
                            try {
                                jdbcTemplate.execute(statement);
                                executedStatements++;
                                System.out.println("✓ Executed statement " + executedStatements + ": " + statement.substring(0, Math.min(80, statement.length())) + "...");
                            } catch (Exception e) {
                                // Log but continue - some statements might fail
                                System.out.println("⚠ Statement " + (executedStatements + 1) + " failed: " + e.getMessage());
                                System.out.println("⚠ Statement was: " + statement.substring(0, Math.min(100, statement.length())) + "...");
                            }
                        }
                        currentStatement = new StringBuilder();
                    }
                } else {
                    // Skip DDL statements but reset the current statement if we were building one
                    if (trimmedLine.endsWith(";")) {
                        currentStatement = new StringBuilder();
                    }
                }
            }
            
            System.out.println("✓ Database data initialization completed. Executed " + executedStatements + " statements.");
            
        } catch (IOException e) {
            System.err.println("✗ Error reading ex4.sql file: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("✗ Error initializing database: " + e.getMessage());
            throw e;
        }
    }
}