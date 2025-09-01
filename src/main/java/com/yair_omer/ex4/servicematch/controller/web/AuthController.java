package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User()); // username, password
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult br,
                           Model model) {
        if (br.hasErrors()) return "auth/register";
        try {
            user.setPassword(encoder.encode(user.getPassword()));
            if (user.getRole() == null || user.getRole().isBlank()) {
                user.setRole("USER");
            }
            userRepo.save(user);
            // אחרי הרשמה → חזור ל־login עם פרמטר success
            return "redirect:/login?registered";
        } catch (DataIntegrityViolationException e) {
            br.rejectValue("username", "dup", "Username already exists");
            return "auth/register";
        }
    }

}
