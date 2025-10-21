package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.dto.RegisterDTO;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    public String login(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            return "redirect:/";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("dto", new RegisterDTO());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("dto") RegisterDTO dto,
                           BindingResult binding) {
        if (binding.hasErrors()) {
            return "auth/register";
        }

        if (!"SEEKER".equals(dto.getRole()) && !"PROVIDER".equals(dto.getRole())) {
            binding.rejectValue("role", "role.invalid", "Role must be SEEKER or PROVIDER");
            return "auth/register";
        }

        String email = dto.getEmail().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            // Check if the existing user is banned
            var existingUser = users.findByEmailIgnoreCase(email);
            if (existingUser.isPresent() && existingUser.get().getBanned() != null && existingUser.get().getBanned()) {
                binding.rejectValue("email", "email.banned", "This email address is banned and cannot be used for registration");
            } else {
                binding.rejectValue("email", "email.used", "Email already registered");
            }
            return "auth/register";
        }

        User u = new User();
        u.setFirstName(dto.getFirstName().trim());
        u.setLastName(dto.getLastName().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(dto.getPassword()));
        u.setRole(dto.getRole());
        users.save(u);

        return "redirect:/login?registered";
    }
}
