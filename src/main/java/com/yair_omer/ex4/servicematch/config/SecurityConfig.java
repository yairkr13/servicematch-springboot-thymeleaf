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

import java.util.stream.Collectors; // חשוב לג'אווה 8

@Configuration
public class SecurityConfig {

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
                    .build();
        };
    }

    // מתודה קטנה למיפוי alias -> email (לנוחות בפיתוח)
    private String mapAliasToEmail(String alias) {
        switch (alias) {
            case "admin":    return "admin@example.com";
            case "seeker":   return "seeker@example.com";
            case "provider": return "provider@example.com";
            default:         return alias;
        }
    }

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register",
                                "/css/**", "/js/**", "/images/**", "/webjars/**",
                                "/.well-known/**", "/error**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/requests/**").hasRole("SEEKER")
                        .requestMatchers("/categories/**").hasRole("PROVIDER")
                        .requestMatchers("/proposals/**", "/browse/**").hasRole("PROVIDER")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login") // השדות: username/password (username=אימייל)
                        .successHandler((request, response, authentication) -> {
                            // בג'אווה 8 אין toList() – משתמשים ב-Collectors.toList()
                            var roles = authentication.getAuthorities().stream()
                                    .map(a -> a.getAuthority())
                                    .collect(Collectors.toList());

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
                .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"));

        return http.build();
    }
}
