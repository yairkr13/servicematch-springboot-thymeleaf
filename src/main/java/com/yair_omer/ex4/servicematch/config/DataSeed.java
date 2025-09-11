package com.yair_omer.ex4.servicematch.config;

// ניטרול זריעת דאטה בקוד - עוברים ל-data.sql בלבד.
// אם תרצה להחזיר בעתיד, אפשר לשחזר את CommandLineRunner שהיה כאן.

import org.springframework.context.annotation.Configuration;

@Configuration
@Deprecated // משתמשים ב-data.sql, לא ב-seed בקוד
public class DataSeed {
    // בכוונה ריק.
}