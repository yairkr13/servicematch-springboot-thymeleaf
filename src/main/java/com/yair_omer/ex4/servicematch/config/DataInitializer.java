package com.yair_omer.ex4.servicematch.config;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.UserProfileRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.ProposalRepository;
import com.yair_omer.ex4.servicematch.repo.ProviderStatsRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@Order(150) // Run after DatabaseInitializer but before PasswordHashUpdater
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final UserProfileRepository userProfileRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final ProposalRepository proposalRepository;
    private final ProviderStatsRepository providerStatsRepository;

    public DataInitializer(UserRepository userRepository, 
                          CategoryRepository categoryRepository,
                          UserProfileRepository userProfileRepository,
                          ServiceRequestRepository serviceRequestRepository,
                          ProposalRepository proposalRepository,
                          ProviderStatsRepository providerStatsRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.userProfileRepository = userProfileRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.proposalRepository = proposalRepository;
        this.providerStatsRepository = providerStatsRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("Starting data initialization with proper entity relationships...");
        
        try {
            // Check if data already exists - only skip if we have the complete expected dataset
            long userCount = userRepository.count();
            long categoryCount = categoryRepository.count();
            long requestCount = serviceRequestRepository.count();
            long proposalCount = proposalRepository.count();
            
            // Expected: 7 users, 10 categories, 4 requests, 4 proposals
            if (userCount >= 7 && categoryCount >= 10 && requestCount >= 4 && proposalCount >= 4) {
                System.out.println("✓ Complete dataset already exists (Users: " + userCount + ", Categories: " + categoryCount + ", Requests: " + requestCount + ", Proposals: " + proposalCount + "), skipping initialization");
                return;
            }
            
            System.out.println("Database appears empty or incomplete, initializing default data...");

            // Initialize categories first
            initializeCategories();
            
            // Initialize users
            initializeUsers();
            
            // Initialize user profiles (simplified)
            initializeUserProfiles();
            
            // Initialize sample service requests
            initializeServiceRequests();
            
            // Initialize proposals
            initializeProposals();
            
            // Initialize provider stats (required for browse functionality)
            initializeProviderStats();
            
            System.out.println("✓ Data initialization completed successfully");
            System.out.println("Final counts - Users: " + userRepository.count() + 
                             ", Categories: " + categoryRepository.count() + 
                             ", Requests: " + serviceRequestRepository.count() + 
                             ", Proposals: " + proposalRepository.count());
            
        } catch (Exception e) {
            System.err.println("✗ Error during data initialization: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    private void initializeCategories() {
        
        List<String> categoryNames = Arrays.asList(
            "Web Development",
            "Graphic Design", 
            "Writing & Translation",
            "Digital Marketing",
            "Video & Animation",
            "Music & Audio",
            "Programming & Tech",
            "Business",
            "Lifestyle",
            "Home & Garden"
        );
        
        int createdCategories = 0;
        for (String name : categoryNames) {
            if (!categoryRepository.findByNameIgnoreCase(name).isPresent()) {
                Category category = new Category();
                category.setName(name);
                categoryRepository.save(category);
                createdCategories++;
            }
        }
        if (createdCategories > 0) {
            System.out.println("✓ Created " + createdCategories + " categories");
        }
    }
    
    private void initializeUsers() {
        int createdUsers = 0;
        
        // Admin user
        createdUsers += createUser("admin@servicematch.com", "PLACEHOLDER", "ADMIN", "Admin", "User");
        
        // Seekers
        createdUsers += createUser("john.seeker@email.com", "PLACEHOLDER", "SEEKER", "John", "Smith");
        createdUsers += createUser("sarah.client@email.com", "PLACEHOLDER", "SEEKER", "Sarah", "Johnson");
        createdUsers += createUser("mike.buyer@email.com", "PLACEHOLDER", "SEEKER", "Mike", "Davis");
        
        // Providers
        createdUsers += createUser("alice.dev@email.com", "PLACEHOLDER", "PROVIDER", "Alice", "Wilson");
        createdUsers += createUser("bob.designer@email.com", "PLACEHOLDER", "PROVIDER", "Bob", "Brown");
        createdUsers += createUser("emma.writer@email.com", "PLACEHOLDER", "PROVIDER", "Emma", "Taylor");
        
        if (createdUsers > 0) {
            System.out.println("✓ Created " + createdUsers + " users");
        }
    }
    
    private int createUser(String email, String password, String role, String firstName, String lastName) {
        if (!userRepository.findByEmailIgnoreCase(email).isPresent()) {
            User user = new User();
            user.setEmail(email);
            user.setPassword(password);
            user.setRole(role);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setIsPro(false); // Set default isPro value
            userRepository.save(user);
            return 1;
        }
        return 0;
    }
    
    private void initializeUserProfiles() {
        
        try {
            // Small delay to ensure users are fully committed
            Thread.sleep(100);
            
            // Create basic profiles for seekers (so they can edit them)
            createUserProfile("john.seeker@email.com", 
                null, // No bio for seekers initially
                null, // No location initially
                null, // No skills for seekers
                null, // No years of experience for seekers
                null);
                
            createUserProfile("sarah.client@email.com", 
                null,
                null,
                null,
                null,
                null);
                
            createUserProfile("mike.buyer@email.com", 
                null,
                null,
                null,
                null,
                null);
            
            // Create profile for Alice (Web Developer) - without categories for now
            createUserProfile("alice.dev@email.com", 
                "Full-stack developer with expertise in Spring Boot and React",
                "Tel Aviv, Israel",
                "Java, Spring Boot, React, MySQL, JavaScript",
                5,
                null);
                
            // Create profile for Bob (Graphic Designer) - without categories for now
            createUserProfile("bob.designer@email.com",
                "Creative graphic designer specializing in brand identity and web design", 
                "Haifa, Israel",
                "Photoshop, Illustrator, Figma, Branding, UI/UX",
                3,
                null);
                
            // Create profile for Emma (Writer) - without categories for now
            createUserProfile("emma.writer@email.com",
                "Professional content writer and translator with multilingual skills",
                "Jerusalem, Israel", 
                "Content Writing, Translation, SEO, Copywriting",
                4,
                null);
                
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("⚠ Thread interrupted during profile initialization");
        }
    }
    
    private void createUserProfile(String userEmail, String bio, String location, 
                                 String skills, Integer yearsOfExperience, 
                                 List<String> categoryNames) {
        try {
            User user = userRepository.findByEmailIgnoreCase(userEmail).orElse(null);
            if (user == null) {
                System.out.println("⚠ User not found for profile creation: " + userEmail);
                return;
            }
            
            // Check if profile already exists
            if (userProfileRepository.findByUserId(user.getId()).isPresent()) {
                System.out.println("⚠ Profile already exists for: " + userEmail);
                return;
            }
            
            // Create a simple profile without complex relationships
            UserProfile profile = new UserProfile();
            profile.setUser(user);
            profile.setBio(bio);
            profile.setLocation(location);
            profile.setSkills(skills);
            profile.setYearsOfExperience(yearsOfExperience);
            
            // Skip categories for now to avoid complexity
            // if ("PROVIDER".equals(user.getRole()) && categoryNames != null) {
            //     List<Category> categories = categoryNames.stream()
            //         .map(name -> categoryRepository.findByNameIgnoreCase(name).orElse(null))
            //         .filter(cat -> cat != null)
            //         .toList();
            //     profile.setSpecializedCategories(categories);
            // }
            
            userProfileRepository.save(profile);
            
        } catch (Exception e) {
            System.out.println("⚠ Failed to create profile for " + userEmail + ": " + e.getMessage());
            e.printStackTrace();
            // Don't rethrow - continue with other profiles
        }
    }
    
    private void initializeServiceRequests() {
        
        // Check if service requests already exist
        if (serviceRequestRepository.count() > 0) {
            System.out.println("⚠ Service requests already exist, skipping");
            return;
        }
        
        // Get users and categories
        User john = userRepository.findByEmailIgnoreCase("john.seeker@email.com").orElse(null);
        User sarah = userRepository.findByEmailIgnoreCase("sarah.client@email.com").orElse(null);
        User mike = userRepository.findByEmailIgnoreCase("mike.buyer@email.com").orElse(null);
        
        Category webDev = categoryRepository.findByNameIgnoreCase("Web Development").orElse(null);
        Category graphicDesign = categoryRepository.findByNameIgnoreCase("Graphic Design").orElse(null);
        Category writing = categoryRepository.findByNameIgnoreCase("Writing & Translation").orElse(null);
        Category programming = categoryRepository.findByNameIgnoreCase("Programming & Tech").orElse(null);
        
        if (john != null && webDev != null) {
            createServiceRequest("E-commerce Website Development", 
                "Need a modern e-commerce website with payment integration and admin panel",
                webDev, john, "2025-10-15");
        }
        
        if (sarah != null && graphicDesign != null) {
            createServiceRequest("Company Logo Design",
                "Looking for a professional logo design for my startup company", 
                graphicDesign, sarah, "2025-09-30");
        }
        
        if (john != null && writing != null) {
            createServiceRequest("Content Writing for Blog",
                "Need high-quality blog posts about technology trends",
                writing, john, "2025-10-01");
        }
        
        if (sarah != null && programming != null) {
            createServiceRequest("Mobile App Development",
                "Require a mobile app for iOS and Android platforms",
                programming, sarah, "2025-11-01");
        }
    }
    
    private void createServiceRequest(String title, String description, Category category, User seeker, String desiredDate) {
        try {
            ServiceRequest request = new ServiceRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setCategory(category);
            request.setSeeker(seeker);
            request.setStatus(RequestStatus.OPEN);
            try {
                request.setDesiredDate(LocalDate.parse(desiredDate));
            } catch (Exception e) {
                // If date parsing fails, just leave it null
                System.out.println("⚠ Could not parse date: " + desiredDate);
            }
            
            serviceRequestRepository.save(request);
            System.out.println("✓ Created service request: " + title);
        } catch (Exception e) {
            System.out.println("⚠ Failed to create service request: " + title + " - " + e.getMessage());
        }
    }
    
    private void initializeProposals() {
        
        // Check if proposals already exist
        if (proposalRepository.count() > 0) {
            System.out.println("⚠ Proposals already exist, skipping");
            return;
        }
        
        try {
            // Small delay to ensure service requests are fully committed
            Thread.sleep(100);
            
            // Get users and requests
            User alice = userRepository.findByEmailIgnoreCase("alice.dev@email.com").orElse(null);
            User bob = userRepository.findByEmailIgnoreCase("bob.designer@email.com").orElse(null);
            User emma = userRepository.findByEmailIgnoreCase("emma.writer@email.com").orElse(null);
            
            List<ServiceRequest> requests = serviceRequestRepository.findAll();
            
            if (requests.size() >= 4 && alice != null && bob != null && emma != null) {
                ServiceRequest webDevRequest = requests.stream()
                    .filter(r -> "E-commerce Website Development".equals(r.getTitle()))
                    .findFirst().orElse(null);
                ServiceRequest logoRequest = requests.stream()
                    .filter(r -> "Company Logo Design".equals(r.getTitle()))
                    .findFirst().orElse(null);
                ServiceRequest writingRequest = requests.stream()
                    .filter(r -> "Content Writing for Blog".equals(r.getTitle()))
                    .findFirst().orElse(null);
                
                // Create proposals matching ex4.sql
                if (webDevRequest != null && alice != null) {
                    createProposal(webDevRequest, alice, new BigDecimal("2500.00"), 
                        "I can build a modern e-commerce website using Spring Boot and React. I have 5 years of experience in web development.");
                }
                
                if (logoRequest != null && bob != null) {
                    createProposal(logoRequest, bob, new BigDecimal("500.00"), 
                        "I specialize in logo design and brand identity. I can create a unique and professional logo for your startup.");
                }
                
                if (writingRequest != null && emma != null) {
                    createProposal(writingRequest, emma, new BigDecimal("300.00"), 
                        "I am an experienced content writer with expertise in technology topics. I can deliver high-quality blog posts.");
                }
                
                if (webDevRequest != null && bob != null) {
                    createProposal(webDevRequest, bob, new BigDecimal("2800.00"), 
                        "I can create a beautiful and functional e-commerce website with modern design principles.");
                }
            } else {
                System.out.println("⚠ Not enough data to create proposals (Requests: " + requests.size() + ", Alice: " + (alice != null) + ", Bob: " + (bob != null) + ", Emma: " + (emma != null) + ")");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("⚠ Thread interrupted during proposal initialization");
        }
    }
    
    private void createProposal(ServiceRequest request, User provider, BigDecimal price, String message) {
        try {
            Proposal proposal = new Proposal();
            proposal.setServiceRequest(request);
            proposal.setProvider(provider);
            proposal.setPrice(price);
            proposal.setMessage(message);
            proposal.setStatus(ProposalStatus.PENDING);
            
            proposalRepository.save(proposal);
        } catch (Exception e) {
            System.out.println("⚠ Failed to create proposal: " + e.getMessage());
        }
    }

    private void initializeProviderStats() {
        
        try {
            // Check if provider stats already exist
            if (providerStatsRepository.count() > 0) {
                System.out.println("⚠ Provider stats already exist, skipping");
                return;
            }
            
            // Get all providers
            User alice = userRepository.findByEmailIgnoreCase("alice.dev@email.com").orElse(null);
            User bob = userRepository.findByEmailIgnoreCase("bob.designer@email.com").orElse(null);
            User emma = userRepository.findByEmailIgnoreCase("emma.writer@email.com").orElse(null);
            
            // Create stats for each provider
            if (alice != null) createProviderStats(alice);
            if (bob != null) createProviderStats(bob);
            if (emma != null) createProviderStats(emma);
            
        } catch (Exception e) {
            System.out.println("⚠ Error initializing provider stats: " + e.getMessage());
            e.printStackTrace();
            // Don't throw - provider stats are not critical for basic functionality
        }
    }
    
    private void createProviderStats(User provider) {
        try {
            // Check if stats already exist for this provider
            if (providerStatsRepository.findByProviderId(provider.getId()).isPresent()) {
                System.out.println("⚠ Stats already exist for provider: " + provider.getFirstName());
                return;
            }
            
            // Create stats with proper @MapsId handling
            ProviderStats stats = new ProviderStats();
            stats.setProvider(provider); // This will automatically set the providerId via @MapsId
            stats.setTotalProposals(0);
            stats.setAcceptedProposals(0);
            stats.setCompletedJobs(0);
            stats.setTotalRatings(0);
            
            providerStatsRepository.save(stats);
            
        } catch (Exception e) {
            System.out.println("⚠ Failed to create stats for provider: " + provider.getFirstName() + " - " + e.getMessage());
            e.printStackTrace();
            // Don't rethrow - continue with other providers
        }
    }


}