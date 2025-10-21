package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.repo.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class CustomAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final UserRepository userRepository;

    public CustomAuthenticationFailureHandler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                      AuthenticationException exception) throws IOException, ServletException {
        
        String username = request.getParameter("username");
        String errorMessage = "Invalid email or password";
        
        System.out.println("=== Authentication Failure Debug ===");
        System.out.println("Username: " + username);
        System.out.println("Exception type: " + exception.getClass().getSimpleName());
        System.out.println("Exception message: " + exception.getMessage());
        
        // Always check if the user exists and is banned, regardless of exception type
        if (username != null && !username.trim().isEmpty()) {
            try {
                String normalizedUsername = username.trim().toLowerCase();
                
                // Handle alias mapping like the UserDetailsService does
                if (!normalizedUsername.contains("@")) {
                    switch (normalizedUsername) {
                        case "admin": normalizedUsername = "admin@servicematch.com"; break;
                        case "seeker": normalizedUsername = "john.seeker@email.com"; break;
                        case "provider": normalizedUsername = "alice.dev@email.com"; break;
                    }
                }
                
                var user = userRepository.findByEmailIgnoreCase(normalizedUsername);
                if (user.isPresent()) {
                    System.out.println("User found: " + user.get().getEmail() + ", banned: " + user.get().getBanned());
                    if (user.get().getBanned() != null && user.get().getBanned()) {
                        errorMessage = "Your account has been banned. Please contact support for assistance.";
                        System.out.println("Setting banned user message");
                    } else {
                        System.out.println("User exists but is not banned");
                    }
                } else {
                    System.out.println("User not found in database");
                }
            } catch (Exception e) {
                System.err.println("Error checking banned status for user: " + username + " - " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("Username is null or empty");
        }
        
        System.out.println("Final error message: " + errorMessage);
        System.out.println("=== End Debug ===");
        
        // Redirect to login page with error message
        String encodedMessage = URLEncoder.encode(errorMessage, StandardCharsets.UTF_8);
        setDefaultFailureUrl("/login?error&message=" + encodedMessage);
        super.onAuthenticationFailure(request, response, exception);
    }
}