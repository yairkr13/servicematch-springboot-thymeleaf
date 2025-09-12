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

    /** טענת משתמשים מה-DB למבנה UserDetails; .roles(...) יוצר סמכויות כ-ROLE_xxx */
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepo) {
        return username -> userRepo.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getPassword())         // צפוי להיות כבר מוצפן ב-BCrypt
                        .roles(u.getRole())                // דוגמה: "ADMIN" / "SEEKER" / "PROVIDER"
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** הרשאות, לוגין/לוגאאוט, דף 403, ניתוב הצלחה ל-"/" */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF נשאר פעיל כברירת מחדל (מומלץ לטפסי POST)
                .authorizeHttpRequests(auth -> auth
                        // פתוח לכולם
                        .requestMatchers(
                                "/", "/login", "/register",
                                "/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/.well-known/**", "/error**"
                        ).permitAll()

                        // אזורים לפי תפקיד
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/requests/**").hasRole("SEEKER")
                        .requestMatchers("/proposals/**", "/browse/**").hasRole("PROVIDER")

                        // כל השאר דורש התחברות
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> {
                            var roles = authentication.getAuthorities().stream()
                                    .map(a -> a.getAuthority())
                                    .toList();
                            if (roles.contains("ROLE_SEEKER")) {
                                response.sendRedirect("/requests");
                            } else if (roles.contains("ROLE_PROVIDER")) {
                                response.sendRedirect("/browse");
                            } else if (roles.contains("ROLE_ADMIN")) {
                                response.sendRedirect("/admin");
                            } else {
                                response.sendRedirect("/");
                            }
                        })
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/error/403")
                );

        return http.build();
    }
}
