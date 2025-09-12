package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final JdbcTemplate jdbc;
    private final UserRepository users;
    private final CategoryRepository cats;
    private final ServiceRequestRepository requests;
    private final ProposalRepository proposals;
    private final PasswordEncoder enc;

    public AdminController(JdbcTemplate jdbc,
                           UserRepository users,
                           CategoryRepository cats,
                           ServiceRequestRepository requests,
                           ProposalRepository proposals,
                           PasswordEncoder enc) {
        this.jdbc = jdbc;
        this.users = users;
        this.cats = cats;
        this.requests = requests;
        this.proposals = proposals;
        this.enc = enc;
    }

    @GetMapping
    public String panel(@RequestParam(value = "msg", required = false) String msg, Model model) {
        model.addAttribute("msg", msg);
        model.addAttribute("counts", new Counts(
                users.count(), cats.count(), requests.count(), proposals.count()
        ));
        return "admin/panel";
    }

    @PostMapping("/reset")
    public String reset(@RequestParam("confirm") String confirm, RedirectAttributes ra) {
        if (!"RESET".equals(confirm)) {
            ra.addAttribute("msg", "Type RESET to confirm.");
            return "redirect:/admin";
        }

        jdbc.execute("SET FOREIGN_KEY_CHECKS=0");
        jdbc.execute("TRUNCATE TABLE proposals");
        jdbc.execute("TRUNCATE TABLE service_requests");
        jdbc.execute("TRUNCATE TABLE categories");
        jdbc.execute("TRUNCATE TABLE users");
        jdbc.execute("SET FOREIGN_KEY_CHECKS=1");

        seedDefaults();

        ra.addAttribute("msg", "Database has been reset and reseeded.");
        return "redirect:/admin";
    }

    /* ===== helpers ===== */

    private void seedDefaults() {
        // משתמשים - אימייל בלבד
        upsertUser("admin@example.com",     "123123", "ADMIN",    "Admin",    "User");
        upsertUser("seeker@example.com",   "123123", "SEEKER",   "Seeker",   "One");
        upsertUser("provider@example.com", "123123", "PROVIDER", "Provider", "One");

        // קטגוריות
        Category plumbing    = upsertCategory("Plumbing");
        Category electrician = upsertCategory("Electrician");
        upsertCategory("Cleaning");
        upsertCategory("IT Support");

        // טוענים לפי אימייל
        User seeker   = users.findByEmailIgnoreCase("seeker@example.com").orElseThrow();
        User provider = users.findByEmailIgnoreCase("provider@example.com").orElseThrow();

        // בקשות לדוגמה
        ServiceRequest r1 = new ServiceRequest();
        r1.setTitle("Fix kitchen sink leak");
        r1.setDescription("Water dripping under the sink. Need quick fix today.");
        r1.setCategory(plumbing);
        r1.setSeeker(seeker);
        r1.setStatus(RequestStatus.OPEN);
        requests.save(r1);

        ServiceRequest r2 = new ServiceRequest();
        r2.setTitle("Install ceiling lights");
        r2.setDescription("Need to install 4 LED ceiling lights in living room.");
        r2.setCategory(electrician);
        r2.setSeeker(seeker);
        r2.setStatus(RequestStatus.OPEN);
        requests.save(r2);

        // הצעת מחיר לדוגמה
        Proposal p = new Proposal();
        p.setServiceRequest(r1);
        p.setProvider(provider);
        p.setPrice(new BigDecimal("350.00"));
        p.setMessage("Available today afternoon, includes parts.");
        p.setStatus(ProposalStatus.PENDING);
        proposals.save(p);
    }

    private void upsertUser(String emailRaw,
                            String rawPassword,
                            String role,
                            String firstName,
                            String lastName) {

        final String email = emailRaw.trim().toLowerCase();

        users.findByEmailIgnoreCase(email).ifPresentOrElse(u -> {
            u.setEmail(email);
            u.setFirstName(firstName);
            u.setLastName(lastName);
            u.setRole(role);
            u.setPassword(enc.encode(rawPassword));
            users.save(u);
        }, () -> {
            User u = new User();
            u.setEmail(email);
            u.setFirstName(firstName);
            u.setLastName(lastName);
            u.setRole(role);
            u.setPassword(enc.encode(rawPassword));
            users.save(u);
        });
    }

    private Category upsertCategory(String name) {
        return cats.findByNameIgnoreCase(name).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            return cats.save(c);
        });
    }

    public record Counts(long users, long categories, long requests, long proposals) {}
}
