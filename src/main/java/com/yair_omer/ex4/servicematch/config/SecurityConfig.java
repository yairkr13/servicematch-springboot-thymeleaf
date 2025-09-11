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

    /** טוען משתמשים מה-DB וממפה ל-UserDetails (הסיסמה שמורה כבר ב-BCrypt). */
    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepo) {
        return username -> userRepo.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getPassword())
                        .roles(u.getRole()) // למשל ADMIN / SEEKER / PROVIDER (בלי ROLE_ בטבלה)
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** הרשאות, לוגין/לוגאאוט, דף 403, וניתוב הצלחה קבוע ל-"/". */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // השארת CSRF פעיל (ברירת מחדל) – חשוב לטפסי POST
                .authorizeHttpRequests(auth -> auth
                        // פתוחים לכולם
                        .requestMatchers("/", "/login", "/register",
                                "/css/**", "/js/**", "/images/**", "/webjars/**", "/.well-known/**", "/error").permitAll()
                        // אזורים מוגני תפקיד
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/requests/**").hasRole("SEEKER")
                        .requestMatchers("/proposals/**").hasRole("PROVIDER")
                        // כל השאר – דורש התחברות
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")              // דף הלוגין שלך (GET)
                        .loginProcessingUrl("/login")     // ה-POST מהטופס
                        .defaultSuccessUrl("/", true)     // תמיד נוחתים על "/"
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
