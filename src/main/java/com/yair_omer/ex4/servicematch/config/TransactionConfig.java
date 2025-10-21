package com.yair_omer.ex4.servicematch.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
public class TransactionConfig {
    // This class ensures proper transaction management is enabled
    // and provides better error handling for database operations
}