package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;



@Configuration
public class SecurityConfig {

    private final CustomAuthenticationFailureHandler customAuthenticationFailureHandler;

    public SecurityConfig(CustomAuthenticationFailureHandler customAuthenticationFailureHandler) {
        this.customAuthenticationFailureHandler = customAuthenticationFailureHandler;
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository users) {
        return rawInput -> {
            final String normalized = (rawInput == null ? "" : rawInput.trim().toLowerCase());

            // מיפוי קיצורים -> אימיילים, בלי לשנות משתנים (final/effectively final)
            final String login = !normalized.contains("@")
                    ? mapAliasToEmail(normalized)
                    : normalized;

            var u = users.findByEmailIgnoreCase(login)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + login));

            return org.springframework.security.core.userdetails.User
                    .withUsername(u.getEmail()) // principal יהיה האימייל
                    .password(u.getPassword())
                    .roles(u.getRole())
                    .disabled(u.getBanned() != null && u.getBanned()) // Prevent banned users from logging in
                    .build();
        };
    }

    // מתודה קטנה למיפוי alias -> email (לנוחות בפיתוח)
    private String mapAliasToEmail(String alias) {
        switch (alias) {
            case "admin":    return "admin@servicematch.com";
            case "seeker":   return "john.seeker@email.com";
            case "provider": return "alice.dev@email.com";
            default:         return alias;
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Public routes
                        .requestMatchers("/", "/login", "/register", "/leaderboard",
                                "/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/.well-known/**", "/error**").permitAll()
                        
                        // Admin routes
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        
                        // Profile routes - all authenticated users
                        .requestMatchers("/profile/**").authenticated()
                        
                        // Requests routes - SEEKER role required (ensures authentication)
                        .requestMatchers("/requests/**").hasRole("SEEKER")
                        
                        // AI generation API - SEEKER role required
                        .requestMatchers("/api/job-gen/**").hasRole("SEEKER")
                        
                        // Ban check API - all authenticated users
                        .requestMatchers("/api/check-ban-status").authenticated()
                        
                        // Provider routes
                        .requestMatchers("/categories/**").hasAnyRole("PROVIDER", "ADMIN")
                        .requestMatchers("/proposals/**", "/browse/**").hasRole("PROVIDER")
                        .requestMatchers("/applications/apply/**", "/applications/my").hasRole("PROVIDER")
                        
                        // Seeker-specific application routes
                        .requestMatchers("/applications/request/**", "/applications/approve/**", "/applications/reject/**").hasRole("SEEKER")
                        
                        // Rating routes
                        .requestMatchers("/ratings/**").hasRole("SEEKER")
                        
                        // All other routes require authentication
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login") // השדות: username/password (username=אימייל)
                        .defaultSuccessUrl("/", true) // Always redirect to home page after login
                        .failureHandler(customAuthenticationFailureHandler)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"))
                .headers(headers -> {
                        headers.frameOptions(frameOptions -> frameOptions.sameOrigin());
                        headers.contentTypeOptions(withDefaults());
                        headers.httpStrictTransportSecurity(hstsConfig -> hstsConfig
                                .maxAgeInSeconds(31536000)
                                .includeSubDomains(true));
                });

        return http.build();
    }
}
