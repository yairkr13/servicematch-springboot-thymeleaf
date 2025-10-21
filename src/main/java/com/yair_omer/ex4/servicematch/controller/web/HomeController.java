package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UserRepository users;

    public HomeController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/")
    public String home(Authentication auth, Model model) {
        if (auth != null && auth.isAuthenticated()) {
            users.findByEmailIgnoreCase(auth.getName()).ifPresent(u -> {
                model.addAttribute("currentUser", u);
                model.addAttribute("user", u); // For PRO upgrade check
                // Set admin flag for template
                if ("ADMIN".equals(u.getRole())) {
                    model.addAttribute("isAdmin", true);
                }
            });
        }
        return "index";
    }
}
