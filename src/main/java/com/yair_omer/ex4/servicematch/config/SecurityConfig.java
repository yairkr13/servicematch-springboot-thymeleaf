package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /**
     * Load users from DB and adapt them to Spring Security's UserDetails.
     * Assumes passwords are already BCrypt-encoded in DB.
     */
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepo) {
        return username -> userRepo.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getPassword())   // already BCrypt-encoded
                        .roles(u.getRole())          // e.g. "USER"
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    /** Password encoder used both on registration and during login checks. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** HTTP security configuration. */
    @Bean
    public SecurityFilterChain security(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints:
                        .requestMatchers(
                                "/",                    // allow home page publicly if you want; remove if not needed
                                "/login",
                                "/register",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/.well-known/**"      // safe to allow; avoids devtools-related 404 noise
                        ).permitAll()
                        // Everything else requires authentication:
                        .anyRequest().authenticated()
                )
                // Default login page provided by Spring; after successful login go to "/"
                .formLogin(login -> login
                        .loginPage("/login")              // custom login page
                        .defaultSuccessUrl("/", true)     // after login go home
                        .permitAll()
                )

                // Logout goes back to login with a query param
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout").permitAll()
                )
                // CSRF disabled for development; enable for production or add tokens to forms
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
