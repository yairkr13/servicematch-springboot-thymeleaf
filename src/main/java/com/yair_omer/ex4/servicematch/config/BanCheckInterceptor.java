package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.repo.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class BanCheckInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;

    public BanCheckInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // Skip check for unauthenticated users or system requests
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return true;
        }

        // Skip check for login/logout/error pages to avoid infinite redirects
        String requestURI = request.getRequestURI();
        if (requestURI.startsWith("/login") || requestURI.startsWith("/logout") || 
            requestURI.startsWith("/error") || requestURI.startsWith("/css") || 
            requestURI.startsWith("/js") || requestURI.startsWith("/images") ||
            requestURI.startsWith("/webjars")) {
            return true;
        }

        try {
            String userEmail = auth.getName();
            var user = userRepository.findByEmailIgnoreCase(userEmail);
            
            if (user.isPresent() && user.get().getBanned() != null && user.get().getBanned()) {
                System.out.println("Banned user detected: " + userEmail + " - logging out");
                
                // Add ban notification flag to request
                request.setAttribute("userBanned", true);
                request.setAttribute("banMessage", "Your account has been banned. You will be logged out automatically.");
                
                // For AJAX requests, return JSON response
                if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                    response.setContentType("application/json");
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.getWriter().write("{\"banned\":true,\"message\":\"Your account has been banned. Please log in again.\"}");
                    return false;
                }
                
                // For regular requests, redirect to logout with ban message
                new SecurityContextLogoutHandler().logout(request, response, auth);
                response.sendRedirect("/login?banned=true");
                return false;
            }
        } catch (Exception e) {
            System.err.println("Error checking ban status: " + e.getMessage());
            // Continue with request if there's an error checking ban status
        }

        return true;
    }
}