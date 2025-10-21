package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.*;
import com.yair_omer.ex4.servicematch.service.UserDeletionService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final JdbcTemplate jdbc;
    private final UserRepository users;
    private final CategoryRepository cats;
    private final ServiceRequestRepository requests;
    private final ProposalRepository proposals;
    private final UserProfileRepository userProfiles;
    private final ProviderStatsRepository providerStats;
    private final PasswordEncoder enc;
    private final UserDeletionService userDeletionService;
    private final UserProfileRepository userProfileRepository;

    public AdminController(JdbcTemplate jdbc,
                           UserRepository users,
                           CategoryRepository cats,
                           ServiceRequestRepository requests,
                           ProposalRepository proposals,
                           UserProfileRepository userProfiles,
                           ProviderStatsRepository providerStats,
                           PasswordEncoder enc,
                           UserDeletionService userDeletionService,
                           UserProfileRepository userProfileRepository) {
        this.jdbc = jdbc;
        this.users = users;
        this.cats = cats;
        this.requests = requests;
        this.proposals = proposals;
        this.userProfiles = userProfiles;
        this.providerStats = providerStats;
        this.enc = enc;
        this.userDeletionService = userDeletionService;
        this.userProfileRepository = userProfileRepository;
    }

    @GetMapping
    public String panel(@RequestParam(value = "msg", required = false) String msg, Model model) {
        model.addAttribute("msg", msg);
        model.addAttribute("counts", new Counts(
                users.count(), cats.count(), requests.count(), proposals.count()
        ));
        return "admin/adminPanel";
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(value = "role", required = false) String role,
                           @RequestParam(value = "banned", required = false) String banned,
                           Model model) {
        try {
            // Apply filtering based on parameters
            if (role != null && (role.equals("SEEKER") || role.equals("PROVIDER"))) {
                // Filter by role
                model.addAttribute("users", users.findByRole(role));
                model.addAttribute("filterRole", role);
            } else if ("true".equals(banned)) {
                // Filter for banned users - use in-memory filtering for now
                var allUsers = users.findAll().stream()
                    .filter(user -> user.getBanned() != null && user.getBanned())
                    .collect(java.util.stream.Collectors.toList());
                model.addAttribute("users", allUsers);
                model.addAttribute("filterBanned", "true");
            } else if ("false".equals(banned)) {
                // Filter for active (non-banned) users - use in-memory filtering for now
                var allUsers = users.findAll().stream()
                    .filter(user -> user.getBanned() == null || !user.getBanned())
                    .collect(java.util.stream.Collectors.toList());
                model.addAttribute("users", allUsers);
                model.addAttribute("filterBanned", "false");
            } else {
                // Show all users
                model.addAttribute("users", users.findAll());
            }
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("users", java.util.Collections.emptyList());
            model.addAttribute("error", "Unable to load users: " + e.getMessage());
        }
        
        // Add user profiles for profile pictures
        try {
            var allProfiles = userProfileRepository.findAll();
            var profileMap = new java.util.HashMap<Long, UserProfile>();
            for (var profile : allProfiles) {
                profileMap.put(profile.getUserId(), profile);
            }
            model.addAttribute("userProfiles", profileMap);
        } catch (Exception e) {
            System.err.println("Error loading user profiles: " + e.getMessage());
            model.addAttribute("userProfiles", java.util.Collections.emptyMap());
        }
        
        return "admin/adminUsers";
    }
    
    // Diagnostic endpoint to check database schema
    @GetMapping("/users/debug")
    public String debugUsers(Model model) {
        try {
            // Check if we can query the database
            long userCount = users.count();
            model.addAttribute("message", "Database connection OK. Found " + userCount + " users.");
            
            // Try to get one user and check its fields
            var allUsers = users.findAll();
            if (!allUsers.isEmpty()) {
                var user = allUsers.get(0);
                model.addAttribute("sampleUser", "Email: " + user.getEmail() + 
                    ", Role: " + user.getRole() + 
                    ", Banned: " + user.getBanned() + 
                    ", BannedAt: " + user.getBannedAt());
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "Database error: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Return a simple debug view
        return "admin/debug";
    }

    @PostMapping("/users/{id}/ban")
    public String banUser(@PathVariable Long id, RedirectAttributes ra) {
        try {
            users.findById(id).ifPresentOrElse(user -> {
                if ("ADMIN".equals(user.getRole())) {
                    ra.addFlashAttribute("error", "Cannot ban admin users");
                } else if (user.getBanned() != null && user.getBanned()) {
                    ra.addFlashAttribute("error", "User is already banned");
                } else {
                    user.setBanned(true);
                    users.save(user);
                    ra.addFlashAttribute("success", "User '" + user.getFirstName() + " " + user.getLastName() + "' has been banned successfully");
                }
            }, () -> ra.addFlashAttribute("error", "User not found"));
        } catch (Exception e) {
            System.err.println("Error banning user " + id + ": " + e.getMessage());
            e.printStackTrace();
            ra.addFlashAttribute("error", "Error banning user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/unban")
    public String unbanUser(@PathVariable Long id, RedirectAttributes ra) {
        try {
            users.findById(id).ifPresentOrElse(user -> {
                if (user.getBanned() == null || !user.getBanned()) {
                    ra.addFlashAttribute("error", "User is not banned");
                } else {
                    user.setBanned(false);
                    users.save(user);
                    ra.addFlashAttribute("success", "User '" + user.getFirstName() + " " + user.getLastName() + "' has been unbanned successfully");
                }
            }, () -> ra.addFlashAttribute("error", "User not found"));
        } catch (Exception e) {
            System.err.println("Error unbanning user " + id + ": " + e.getMessage());
            e.printStackTrace();
            ra.addFlashAttribute("error", "Error unbanning user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/requests/{id}/delete")
    public String adminDeleteRequest(@PathVariable Long id, RedirectAttributes ra) {
        try {
            requests.findById(id).ifPresentOrElse(request -> {
                try {
                    System.out.println("Admin deleting request " + id + ": " + request.getTitle());
                    
                    // Delete in correct order to respect foreign key constraints
                    
                    // 1. Delete ratings for proposals of this request (ratings -> proposals)
                    int ratingsDeleted = jdbc.update("DELETE FROM ratings WHERE proposal_id IN (SELECT id FROM proposals WHERE request_id = ?)", id);
                    System.out.println("✓ Deleted " + ratingsDeleted + " ratings");
                    
                    // 2. Delete provider_ratings for applications of this request (provider_ratings -> applications)
                    int providerRatingsDeleted = jdbc.update("DELETE FROM provider_ratings WHERE application_id IN (SELECT id FROM applications WHERE request_id = ?)", id);
                    System.out.println("✓ Deleted " + providerRatingsDeleted + " provider ratings");
                    
                    // 3. Delete applications for this request (applications -> service_requests)
                    int applicationsDeleted = jdbc.update("DELETE FROM applications WHERE request_id = ?", id);
                    System.out.println("✓ Deleted " + applicationsDeleted + " applications");
                    
                    // 4. Delete proposals for this request (proposals -> service_requests)
                    int proposalsDeleted = jdbc.update("DELETE FROM proposals WHERE request_id = ?", id);
                    System.out.println("✓ Deleted " + proposalsDeleted + " proposals");
                    
                    // 5. Finally delete the request
                    requests.delete(request);
                    System.out.println("✓ Deleted request " + id);
                    
                    ra.addFlashAttribute("success", "Request '" + request.getTitle() + "' and all related data deleted successfully");
                    
                } catch (Exception e) {
                    System.err.println("Error deleting request " + id + ": " + e.getMessage());
                    e.printStackTrace();
                    ra.addFlashAttribute("error", "Error deleting request: " + e.getMessage());
                }
            }, () -> ra.addFlashAttribute("error", "Request not found"));
        } catch (Exception e) {
            System.err.println("Error in adminDeleteRequest: " + e.getMessage());
            e.printStackTrace();
            ra.addFlashAttribute("error", "Error deleting request: " + e.getMessage());
        }
        return "redirect:/search?deleted=true";
    }

    @PostMapping("/reset")
    public String reset(@RequestParam("confirm") String confirm, RedirectAttributes ra) {
        if (!"RESET".equals(confirm)) {
            ra.addAttribute("msg", "Type RESET to confirm.");
            return "redirect:/admin";
        }

        try {
            System.out.println("Starting database reset...");
            
            // Disable foreign key checks temporarily for MySQL
            try {
                jdbc.execute("SET FOREIGN_KEY_CHECKS = 0");
                System.out.println("✓ Disabled foreign key checks");
            } catch (Exception e) {
                System.out.println("Note: Could not disable foreign key checks: " + e.getMessage());
            }
            
            // Delete all data in correct order to respect foreign key constraints
            // Start with tables that have no dependencies on them (leaf tables)
            
            // 1. Delete ratings first (references proposals and users)
            int ratingsDeleted = jdbc.update("DELETE FROM ratings");
            System.out.println("✓ Deleted " + ratingsDeleted + " ratings");
            
            // 2. Delete provider ratings (references applications and users)
            int providerRatingsDeleted = jdbc.update("DELETE FROM provider_ratings");
            System.out.println("✓ Deleted " + providerRatingsDeleted + " provider ratings");
            
            // 3. Delete applications (references service_requests and users)
            int applicationsDeleted = jdbc.update("DELETE FROM applications");
            System.out.println("✓ Deleted " + applicationsDeleted + " applications");
            
            // 4. Delete proposals (references service_requests and users)
            int proposalsDeleted = jdbc.update("DELETE FROM proposals");
            System.out.println("✓ Deleted " + proposalsDeleted + " proposals");
            
            // 5. Delete service requests (references categories and users)
            int requestsDeleted = jdbc.update("DELETE FROM service_requests");
            System.out.println("✓ Deleted " + requestsDeleted + " service requests");
            
            // 6. Delete provider categories (many-to-many, references users and categories)
            int providerCategoriesDeleted = jdbc.update("DELETE FROM provider_categories");
            System.out.println("✓ Deleted " + providerCategoriesDeleted + " provider categories");
            
            // 7. Delete user profiles (references users)
            int userProfilesDeleted = jdbc.update("DELETE FROM user_profiles");
            System.out.println("✓ Deleted " + userProfilesDeleted + " user profiles");
            
            // 8. Delete provider stats (references users)
            int providerStatsDeleted = jdbc.update("DELETE FROM provider_stats");
            System.out.println("✓ Deleted " + providerStatsDeleted + " provider stats");
            
            // 9. Delete users (referenced by many tables)
            int usersDeleted = jdbc.update("DELETE FROM users");
            System.out.println("✓ Deleted " + usersDeleted + " users");
            
            // 10. Finally delete categories (referenced by service_requests and provider_categories)
            int categoriesDeleted = jdbc.update("DELETE FROM categories");
            System.out.println("✓ Deleted " + categoriesDeleted + " categories");
            
            // Re-enable foreign key checks
            try {
                jdbc.execute("SET FOREIGN_KEY_CHECKS = 1");
                System.out.println("✓ Re-enabled foreign key checks");
            } catch (Exception e) {
                System.out.println("Note: Could not re-enable foreign key checks: " + e.getMessage());
            }

            // Seed default data
            seedDefaults();
            System.out.println("✓ Database reset and reseeded successfully");

            ra.addAttribute("msg", "Database has been reset and reseeded successfully.");
        } catch (Exception e) {
            System.err.println("Error during reset: " + e.getMessage());
            e.printStackTrace();
            
            // Try to re-enable foreign key checks even if reset failed
            try {
                jdbc.execute("SET FOREIGN_KEY_CHECKS = 1");
            } catch (Exception fkException) {
                System.err.println("Could not re-enable foreign key checks: " + fkException.getMessage());
            }
            
            ra.addAttribute("msg", "Error during reset: " + e.getMessage());
        }
        
        return "redirect:/admin";
    }

    /* ===== helpers ===== */

    private void seedDefaults() {
        // Insert Users (matching ex4.sql)
        upsertUser("admin@servicematch.com", "admin123", "ADMIN", "Admin", "User");
        
        // Seekers
        upsertUser("john.seeker@email.com", "password123", "SEEKER", "John", "Smith");
        upsertUser("sarah.client@email.com", "password123", "SEEKER", "Sarah", "Johnson");
        upsertUser("mike.buyer@email.com", "password123", "SEEKER", "Mike", "Davis");
        
        // Providers
        upsertUser("alice.dev@email.com", "password123", "PROVIDER", "Alice", "Wilson");
        upsertUser("bob.designer@email.com", "password123", "PROVIDER", "Bob", "Brown");
        upsertUser("emma.writer@email.com", "password123", "PROVIDER", "Emma", "Taylor");

        // Insert Categories (matching ex4.sql)
        Category webDev = upsertCategory("Web Development");
        Category graphicDesign = upsertCategory("Graphic Design");
        Category writing = upsertCategory("Writing & Translation");
        Category marketing = upsertCategory("Digital Marketing");
        Category video = upsertCategory("Video & Animation");
        Category music = upsertCategory("Music & Audio");
        Category programming = upsertCategory("Programming & Tech");
        Category business = upsertCategory("Business");
        Category lifestyle = upsertCategory("Lifestyle");
        Category homeGarden = upsertCategory("Home & Garden");

        // Load users for requests
        User johnSeeker = users.findByEmailIgnoreCase("john.seeker@email.com").orElseThrow();
        User sarahSeeker = users.findByEmailIgnoreCase("sarah.client@email.com").orElseThrow();
        User mikeSeeker = users.findByEmailIgnoreCase("mike.buyer@email.com").orElseThrow();
        
        User aliceProvider = users.findByEmailIgnoreCase("alice.dev@email.com").orElseThrow();
        User bobProvider = users.findByEmailIgnoreCase("bob.designer@email.com").orElseThrow();
        User emmaProvider = users.findByEmailIgnoreCase("emma.writer@email.com").orElseThrow();

        // Insert Service Requests (matching ex4.sql)
        ServiceRequest r1 = new ServiceRequest();
        r1.setTitle("E-commerce Website Development");
        r1.setDescription("Need a modern e-commerce website with payment integration and admin panel");
        r1.setCategory(webDev);
        r1.setSeeker(johnSeeker);
        r1.setStatus(RequestStatus.OPEN);
        requests.save(r1);

        ServiceRequest r2 = new ServiceRequest();
        r2.setTitle("Company Logo Design");
        r2.setDescription("Looking for a professional logo design for my startup company");
        r2.setCategory(graphicDesign);
        r2.setSeeker(sarahSeeker);
        r2.setStatus(RequestStatus.OPEN);
        requests.save(r2);

        ServiceRequest r3 = new ServiceRequest();
        r3.setTitle("Content Writing for Blog");
        r3.setDescription("Need high-quality blog posts about technology trends");
        r3.setCategory(writing);
        r3.setSeeker(johnSeeker);
        r3.setStatus(RequestStatus.OPEN);
        requests.save(r3);

        ServiceRequest r4 = new ServiceRequest();
        r4.setTitle("Mobile App Development");
        r4.setDescription("Require a mobile app for iOS and Android platforms");
        r4.setCategory(programming);
        r4.setSeeker(sarahSeeker);
        r4.setStatus(RequestStatus.OPEN);
        requests.save(r4);

        // Insert Proposals (matching ex4.sql)
        Proposal p1 = new Proposal();
        p1.setServiceRequest(r1);
        p1.setProvider(aliceProvider);
        p1.setPrice(new BigDecimal("2500.00"));
        p1.setMessage("I can build a modern e-commerce website using Spring Boot and React. I have 5 years of experience in web development.");
        p1.setStatus(ProposalStatus.PENDING);
        proposals.save(p1);

        Proposal p2 = new Proposal();
        p2.setServiceRequest(r2);
        p2.setProvider(bobProvider);
        p2.setPrice(new BigDecimal("500.00"));
        p2.setMessage("I specialize in logo design and brand identity. I can create a unique and professional logo for your startup.");
        p2.setStatus(ProposalStatus.PENDING);
        proposals.save(p2);

        Proposal p3 = new Proposal();
        p3.setServiceRequest(r3);
        p3.setProvider(emmaProvider);
        p3.setPrice(new BigDecimal("300.00"));
        p3.setMessage("I am an experienced content writer with expertise in technology topics. I can deliver high-quality blog posts.");
        p3.setStatus(ProposalStatus.PENDING);
        proposals.save(p3);

        Proposal p4 = new Proposal();
        p4.setServiceRequest(r1);
        p4.setProvider(bobProvider);
        p4.setPrice(new BigDecimal("2800.00"));
        p4.setMessage("I can create a beautiful and functional e-commerce website with modern design principles.");
        p4.setStatus(ProposalStatus.PENDING);
        proposals.save(p4);

        // Create user profiles for all users (matching ex4.sql)
        createUserProfiles(aliceProvider, bobProvider, emmaProvider, johnSeeker, sarahSeeker, mikeSeeker);
        
        // Create provider categories (matching ex4.sql)
        createProviderCategories(aliceProvider, bobProvider, emmaProvider, webDev, graphicDesign, writing, programming);
        
        // Create provider stats (matching ex4.sql)
        createProviderStats(aliceProvider, bobProvider, emmaProvider);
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
            u.setIsPro(false); // Reset PRO status on reset
            u.setBanned(false); // Ensure user is not banned
            users.save(u);
        }, () -> {
            User u = new User();
            u.setEmail(email);
            u.setFirstName(firstName);
            u.setLastName(lastName);
            u.setRole(role);
            u.setPassword(enc.encode(rawPassword));
            u.setIsPro(false); // New users are not PRO by default
            u.setBanned(false); // New users are not banned by default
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

    private void createUserProfiles(User aliceProvider, User bobProvider, User emmaProvider, 
                                   User johnSeeker, User sarahSeeker, User mikeSeeker) {
        try {
            // Create profiles for providers (matching ex4.sql)
            UserProfile aliceProfile = new UserProfile();
            aliceProfile.setUser(aliceProvider);
            aliceProfile.setBio("Full-stack developer with expertise in Spring Boot and React");
            aliceProfile.setLocation("Tel Aviv, Israel");
            aliceProfile.setSkills("Java, Spring Boot, React, MySQL, JavaScript");
            aliceProfile.setYearsOfExperience(5);
            userProfiles.save(aliceProfile);
            System.out.println("✓ Created profile for Alice (Provider)");

            UserProfile bobProfile = new UserProfile();
            bobProfile.setUser(bobProvider);
            bobProfile.setBio("Creative graphic designer specializing in brand identity and web design");
            bobProfile.setLocation("Haifa, Israel");
            bobProfile.setSkills("Photoshop, Illustrator, Figma, Branding, UI/UX");
            bobProfile.setYearsOfExperience(3);
            userProfiles.save(bobProfile);
            System.out.println("✓ Created profile for Bob (Provider)");

            UserProfile emmaProfile = new UserProfile();
            emmaProfile.setUser(emmaProvider);
            emmaProfile.setBio("Professional content writer and translator with multilingual skills");
            emmaProfile.setLocation("Jerusalem, Israel");
            emmaProfile.setSkills("Content Writing, Translation, SEO, Copywriting");
            emmaProfile.setYearsOfExperience(4);
            userProfiles.save(emmaProfile);
            System.out.println("✓ Created profile for Emma (Provider)");

            // Create basic profiles for seekers (so they can edit them later)
            UserProfile johnProfile = new UserProfile();
            johnProfile.setUser(johnSeeker);
            johnProfile.setLocation("Tel Aviv, Israel");
            userProfiles.save(johnProfile);
            System.out.println("✓ Created profile for John (Seeker)");

            UserProfile sarahProfile = new UserProfile();
            sarahProfile.setUser(sarahSeeker);
            sarahProfile.setLocation("Haifa, Israel");
            userProfiles.save(sarahProfile);
            System.out.println("✓ Created profile for Sarah (Seeker)");

            UserProfile mikeProfile = new UserProfile();
            mikeProfile.setUser(mikeSeeker);
            mikeProfile.setLocation("Jerusalem, Israel");
            userProfiles.save(mikeProfile);
            System.out.println("✓ Created profile for Mike (Seeker)");

            System.out.println("✓ Created user profiles for all users");
        } catch (Exception e) {
            System.err.println("✗ Error creating user profiles: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to create user profiles", e);
        }
    }

    private void createProviderCategories(User aliceProvider, User bobProvider, User emmaProvider,
                                         Category webDev, Category graphicDesign, Category writing, Category programming) {
        try {
            // Insert provider categories (matching ex4.sql)
            jdbc.update("INSERT INTO provider_categories (user_id, category_id) VALUES (?, ?)", aliceProvider.getId(), webDev.getId());
            jdbc.update("INSERT INTO provider_categories (user_id, category_id) VALUES (?, ?)", aliceProvider.getId(), programming.getId());
            jdbc.update("INSERT INTO provider_categories (user_id, category_id) VALUES (?, ?)", bobProvider.getId(), graphicDesign.getId());
            jdbc.update("INSERT INTO provider_categories (user_id, category_id) VALUES (?, ?)", emmaProvider.getId(), writing.getId());

            System.out.println("✓ Created provider categories");
        } catch (Exception e) {
            System.err.println("✗ Error creating provider categories: " + e.getMessage());
            e.printStackTrace();
            // Don't throw - this is not critical for basic functionality
        }
    }

    private void createProviderStats(User aliceProvider, User bobProvider, User emmaProvider) {
        try {
            // Insert provider stats (matching ex4.sql)
            ProviderStats aliceStats = new ProviderStats();
            aliceStats.setProvider(aliceProvider);
            aliceStats.setTotalProposals(1);
            aliceStats.setAcceptedProposals(0);
            aliceStats.setCompletedJobs(0);
            providerStats.save(aliceStats);

            ProviderStats bobStats = new ProviderStats();
            bobStats.setProvider(bobProvider);
            bobStats.setTotalProposals(2);
            bobStats.setAcceptedProposals(0);
            bobStats.setCompletedJobs(0);
            providerStats.save(bobStats);

            ProviderStats emmaStats = new ProviderStats();
            emmaStats.setProvider(emmaProvider);
            emmaStats.setTotalProposals(1);
            emmaStats.setAcceptedProposals(0);
            emmaStats.setCompletedJobs(0);
            providerStats.save(emmaStats);

            System.out.println("✓ Created provider stats");
        } catch (Exception e) {
            System.err.println("✗ Error creating provider stats: " + e.getMessage());
            e.printStackTrace();
            // Don't throw - this is not critical for basic functionality
        }
    }

    public record Counts(long users, long categories, long requests, long proposals) {}
}
