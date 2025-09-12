package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

@ControllerAdvice(annotations = Controller.class)
public class GlobalControllerAdvice {

    private final UserRepository users;

    public GlobalControllerAdvice(UserRepository users) { this.users = users; }

    @ModelAttribute("currentUser")
    public User currentUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        String email = auth.getName(); // נקבע ב-SecurityConfig כ-email
        Optional<User> u = users.findByEmailIgnoreCase(email);
        return u.orElse(null);
    }
}
