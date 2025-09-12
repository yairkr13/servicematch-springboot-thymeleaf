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

        // ניקוי בסיס הנתונים (שם טבלאות – התאם אם שונים)
        jdbc.execute("SET FOREIGN_KEY_CHECKS=0");
        jdbc.execute("TRUNCATE TABLE proposals");
        jdbc.execute("TRUNCATE TABLE service_requests");
        jdbc.execute("TRUNCATE TABLE categories");
        jdbc.execute("TRUNCATE TABLE users");
        jdbc.execute("SET FOREIGN_KEY_CHECKS=1");

        // זריעה מחדש (אותו לוגיקה כמו ב-DataInitializer)
        seedDefaults();

        ra.addAttribute("msg", "Database has been reset and reseeded.");
        return "redirect:/admin";
    }

    /* ===== helpers ===== */

    private void seedDefaults() {
        upsertUser("admin",     "123123", "ADMIN");
        upsertUser("seeker1",   "123123", "SEEKER");
        upsertUser("provider1", "123123", "PROVIDER");

        Category plumbing = upsertCategory("Plumbing");
        Category electrician = upsertCategory("Electrician");
        upsertCategory("Cleaning");
        upsertCategory("IT Support");

        User seeker = users.findByUsername("seeker1").orElseThrow();
        User provider = users.findByUsername("provider1").orElseThrow();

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

        Proposal p = new Proposal();
        p.setServiceRequest(r1);
        p.setProvider(provider);
        p.setPrice(new BigDecimal("350.00"));
        p.setMessage("Available today afternoon, includes parts.");
        p.setStatus(ProposalStatus.PENDING);
        proposals.save(p);
    }

    private void upsertUser(String username, String raw, String role) {
        users.findByUsername(username).ifPresentOrElse(u -> {
            u.setPassword(enc.encode(raw));
            u.setRole(role);
            users.save(u);
        }, () -> {
            User u = new User();
            u.setUsername(username);
            u.setPassword(enc.encode(raw));
            u.setRole(role);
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

    /* אובייקט קטן להצגת מונים בדף */
    public record Counts(long users, long categories, long requests, long proposals) {}
}
