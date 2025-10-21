package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.model.UserProfile;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.ProposalRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import com.yair_omer.ex4.servicematch.repo.UserProfileRepository;
import com.yair_omer.ex4.servicematch.service.UserProfileService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/debug")
public class ProfileDebugController {
    
    @Autowired
    private UserProfileService userProfileService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserProfileRepository userProfileRepository;
    
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;
    
    @Autowired
    private ProposalRepository proposalRepository;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @GetMapping("/profile-status")
    @ResponseBody
    public Map<String, Object> getProfileStatus(Authentication auth) {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // Get current user
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
            if (currentUser == null) {
                status.put("error", "User not found");
                return status;
            }
            
            status.put("userId", currentUser.getId());
            status.put("userEmail", currentUser.getEmail());
            status.put("userRole", currentUser.getRole());
            
            // Check if profile exists
            Optional<UserProfile> profileOpt = userProfileService.findByUserId(currentUser.getId());
            status.put("profileExists", profileOpt.isPresent());
            
            if (profileOpt.isPresent()) {
                UserProfile profile = profileOpt.get();
                status.put("profileId", profile.getUserId());
                status.put("phoneNumber", profile.getPhoneNumber());
                status.put("location", profile.getLocation());
                status.put("bio", profile.getBio());
                status.put("createdAt", profile.getCreatedAt());
                status.put("updatedAt", profile.getUpdatedAt());
            }
            
            status.put("success", true);
            
        } catch (Exception e) {
            status.put("error", e.getMessage());
            status.put("success", false);
        }
        
        return status;
    }
    
    @GetMapping("/test-profile-save")
    @ResponseBody
    public Map<String, Object> testProfileSave(Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Get current user
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
            if (currentUser == null) {
                result.put("error", "User not found");
                return result;
            }
            
            result.put("userFound", true);
            result.put("userId", currentUser.getId());
            result.put("userEmail", currentUser.getEmail());
            result.put("userRole", currentUser.getRole());
            
            // Check if user exists in database
            boolean userExists = userRepository.existsById(currentUser.getId());
            result.put("userExistsInDb", userExists);
            
            // Check if profile already exists
            Optional<UserProfile> existingProfile = userProfileService.findByUserId(currentUser.getId());
            result.put("profileExists", existingProfile.isPresent());
            if (existingProfile.isPresent()) {
                result.put("existingPhone", existingProfile.get().getPhoneNumber());
                result.put("existingLocation", existingProfile.get().getLocation());
            }
            
            // Create test profile data
            UserProfile testProfile = new UserProfile();
            testProfile.setPhoneNumber("555-TEST-123");
            testProfile.setLocation("123 Debug Street");
            
            result.put("testDataCreated", true);
            
            // Try to save
            UserProfile savedProfile = userProfileService.createOrUpdateProfile(currentUser, testProfile);
            
            result.put("success", true);
            result.put("savedProfileId", savedProfile.getUserId());
            result.put("savedPhoneNumber", savedProfile.getPhoneNumber());
            result.put("savedLocation", savedProfile.getLocation());
            result.put("savedCreatedAt", savedProfile.getCreatedAt());
            result.put("savedUpdatedAt", savedProfile.getUpdatedAt());
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
            result.put("success", false);
            
            // Get the root cause
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            result.put("rootCause", rootCause.getMessage());
            result.put("rootCauseType", rootCause.getClass().getSimpleName());
            
            // Get the full stack trace as string
            java.io.StringWriter sw = new java.io.StringWriter();
            java.io.PrintWriter pw = new java.io.PrintWriter(sw);
            e.printStackTrace(pw);
            result.put("stackTrace", sw.toString());
            
            e.printStackTrace();
        }
        
        return result;
    }
    
    @GetMapping("/test-simple-save")
    @ResponseBody
    public Map<String, Object> testSimpleSave(Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Get current user
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
            if (currentUser == null) {
                result.put("error", "User not found");
                return result;
            }
            
            result.put("userFound", true);
            result.put("userId", currentUser.getId());
            result.put("userEmail", currentUser.getEmail());
            
            // Try simple save using direct repository
            Optional<UserProfile> existingOpt = userProfileRepository.findByUserId(currentUser.getId());
            UserProfile profile;
            
            if (existingOpt.isPresent()) {
                profile = existingOpt.get();
                result.put("operation", "update");
            } else {
                profile = new UserProfile();
                profile.setUser(currentUser);
                result.put("operation", "create");
            }
            
            // Set simple data
            profile.setPhoneNumber("555-SIMPLE-TEST");
            profile.setLocation("Simple Test Location");
            
            // Try to save directly
            UserProfile saved = userProfileRepository.save(profile);
            
            result.put("success", true);
            result.put("savedId", saved.getUserId());
            result.put("savedPhone", saved.getPhoneNumber());
            result.put("savedLocation", saved.getLocation());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
            
            // Get root cause
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            result.put("rootCause", rootCause.getMessage());
            result.put("rootCauseType", rootCause.getClass().getSimpleName());
            
            e.printStackTrace();
        }
        
        return result;
    }
    
    @GetMapping("/test-seeker-profile")
    @ResponseBody
    public Map<String, Object> testSeekerProfile(Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Get current user
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
            if (currentUser == null) {
                result.put("error", "User not found");
                return result;
            }
            
            result.put("userFound", true);
            result.put("userId", currentUser.getId());
            result.put("userEmail", currentUser.getEmail());
            result.put("userRole", currentUser.getRole());
            
            // Check if profile exists
            Optional<UserProfile> existingOpt = userProfileRepository.findByUserId(currentUser.getId());
            result.put("profileExists", existingOpt.isPresent());
            
            if (existingOpt.isPresent()) {
                UserProfile existing = existingOpt.get();
                result.put("existingPhone", existing.getPhoneNumber());
                result.put("existingLocation", existing.getLocation());
                result.put("existingBio", existing.getBio());
            }
            
            // Try to create/update a seeker profile with minimal data
            UserProfile profileData = new UserProfile();
            profileData.setPhoneNumber("555-SEEKER-TEST");
            profileData.setLocation("Seeker Test Location");
            // Don't set bio, skills, website, years - these are for providers
            
            UserProfile saved = userProfileService.createOrUpdateProfile(currentUser, profileData);
            
            result.put("success", true);
            result.put("savedId", saved.getUserId());
            result.put("savedPhone", saved.getPhoneNumber());
            result.put("savedLocation", saved.getLocation());
            result.put("operation", existingOpt.isPresent() ? "update" : "create");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("errorType", e.getClass().getSimpleName());
            
            // Get root cause
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            result.put("rootCause", rootCause.getMessage());
            result.put("rootCauseType", rootCause.getClass().getSimpleName());
            
            e.printStackTrace();
        }
        
        return result;
    }
    
    @GetMapping("/check-profiles-after-reset")
    @ResponseBody
    public Map<String, Object> checkProfilesAfterReset() {
        Map<String, Object> debug = new HashMap<>();
        
        try {
            // Get all users and their profile status
            java.util.List<User> allUsers = userRepository.findAll();
            debug.put("totalUsers", allUsers.size());
            
            java.util.List<Map<String, Object>> userProfileStatus = new java.util.ArrayList<>();
            
            for (User user : allUsers) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("email", user.getEmail());
                userInfo.put("role", user.getRole());
                userInfo.put("firstName", user.getFirstName());
                userInfo.put("lastName", user.getLastName());
                
                // Check if profile exists
                Optional<UserProfile> profileOpt = userProfileRepository.findByUserId(user.getId());
                userInfo.put("hasProfile", profileOpt.isPresent());
                
                if (profileOpt.isPresent()) {
                    UserProfile profile = profileOpt.get();
                    userInfo.put("profileLocation", profile.getLocation());
                    userInfo.put("profileBio", profile.getBio());
                    userInfo.put("profileSkills", profile.getSkills());
                    userInfo.put("profileYearsExp", profile.getYearsOfExperience());
                } else {
                    userInfo.put("profileMissing", true);
                }
                
                userProfileStatus.add(userInfo);
            }
            
            debug.put("userProfileStatus", userProfileStatus);
            
            // Count profiles
            long totalProfiles = userProfileRepository.count();
            debug.put("totalProfiles", totalProfiles);
            
            // Check for users without profiles
            long usersWithoutProfiles = allUsers.stream()
                .filter(user -> !userProfileRepository.findByUserId(user.getId()).isPresent())
                .count();
            debug.put("usersWithoutProfiles", usersWithoutProfiles);
            
        } catch (Exception e) {
            debug.put("error", e.getMessage());
            debug.put("stackTrace", java.util.Arrays.toString(e.getStackTrace()));
        }
        
        return debug;
    }

    @GetMapping("/deletion-test")
    @ResponseBody
    public Map<String, Object> debugDeletionTest() {
        Map<String, Object> debug = new HashMap<>();
        
        try {
            // Get counts before any operations
            debug.put("beforeCounts", Map.of(
                "users", userRepository.count(),
                "profiles", userProfileRepository.count(),
                "requests", serviceRequestRepository.count(),
                "proposals", proposalRepository.count(),
                "applications", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM applications", Integer.class),
                "ratings", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ratings", Integer.class),
                "providerRatings", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM provider_ratings", Integer.class)
            ));
            
            // Find a request to test deletion logic (without actually deleting)
            java.util.List<ServiceRequest> requests = serviceRequestRepository.findAll();
            if (!requests.isEmpty()) {
                ServiceRequest testRequest = requests.get(0);
                Long requestId = testRequest.getId();
                
                debug.put("testRequest", Map.of(
                    "id", requestId,
                    "title", testRequest.getTitle(),
                    "status", testRequest.getStatus()
                ));
                
                // Check what would be deleted
                int ratingsCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM ratings WHERE proposal_id IN (SELECT id FROM proposals WHERE request_id = ?)", 
                    Integer.class, requestId);
                int providerRatingsCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM provider_ratings WHERE application_id IN (SELECT id FROM applications WHERE request_id = ?)", 
                    Integer.class, requestId);
                int applicationsCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM applications WHERE request_id = ?", 
                    Integer.class, requestId);
                int proposalsCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM proposals WHERE request_id = ?", 
                    Integer.class, requestId);
                
                debug.put("wouldDelete", Map.of(
                    "ratings", ratingsCount,
                    "providerRatings", providerRatingsCount,
                    "applications", applicationsCount,
                    "proposals", proposalsCount
                ));
            }
            
        } catch (Exception e) {
            debug.put("error", e.getMessage());
            debug.put("stackTrace", java.util.Arrays.toString(e.getStackTrace()));
        }
        
        return debug;
    }
    
    @GetMapping("/create-missing-profiles")
    @ResponseBody
    public Map<String, Object> createMissingProfiles() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            java.util.List<User> allUsers = userRepository.findAll();
            java.util.List<String> createdProfiles = new java.util.ArrayList<>();
            java.util.List<String> errors = new java.util.ArrayList<>();
            
            for (User user : allUsers) {
                try {
                    // Skip admin users
                    if ("ADMIN".equals(user.getRole())) {
                        continue;
                    }
                    
                    // Check if profile already exists
                    if (userProfileRepository.findByUserId(user.getId()).isPresent()) {
                        continue;
                    }
                    
                    // Create basic profile
                    UserProfile profile = new UserProfile();
                    profile.setUser(user);
                    
                    // Set basic data based on role
                    if ("PROVIDER".equals(user.getRole())) {
                        profile.setBio("Professional " + user.getRole().toLowerCase() + " ready to help with your projects");
                        profile.setLocation("Israel");
                        profile.setSkills("Various professional skills");
                        profile.setYearsOfExperience(1);
                    } else {
                        profile.setLocation("Israel");
                    }
                    
                    userProfileRepository.save(profile);
                    createdProfiles.add(user.getEmail() + " (" + user.getRole() + ")");
                    
                } catch (Exception e) {
                    errors.add(user.getEmail() + ": " + e.getMessage());
                }
            }
            
            result.put("success", true);
            result.put("createdProfiles", createdProfiles);
            result.put("errors", errors);
            result.put("totalCreated", createdProfiles.size());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
    

    
    @GetMapping("/pro-status")
    @ResponseBody
    public Map<String, Object> checkProStatus(Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
            if (currentUser == null) {
                result.put("error", "User not found");
                return result;
            }
            
            result.put("userId", currentUser.getId());
            result.put("email", currentUser.getEmail());
            result.put("role", currentUser.getRole());
            result.put("firstName", currentUser.getFirstName());
            result.put("lastName", currentUser.getLastName());
            result.put("isPro", currentUser.getIsPro());
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
    
    @GetMapping("/browse-debug")
    @ResponseBody
    public Map<String, Object> debugBrowseRequests() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // Get all service requests
            java.util.List<ServiceRequest> allRequests = serviceRequestRepository.findAll();
            result.put("totalRequests", allRequests.size());
            
            // Get open requests
            java.util.List<ServiceRequest> openRequests = serviceRequestRepository.findAllByStatusOrderByCreatedAtDesc(
                com.yair_omer.ex4.servicematch.model.RequestStatus.OPEN);
            result.put("openRequests", openRequests.size());
            
            // Get request details
            java.util.List<Map<String, Object>> requestDetails = new java.util.ArrayList<>();
            for (ServiceRequest req : allRequests) {
                Map<String, Object> reqInfo = new HashMap<>();
                reqInfo.put("id", req.getId());
                reqInfo.put("title", req.getTitle());
                reqInfo.put("status", req.getStatus().toString());
                reqInfo.put("categoryId", req.getCategory() != null ? req.getCategory().getId() : null);
                reqInfo.put("categoryName", req.getCategory() != null ? req.getCategory().getName() : null);
                reqInfo.put("seekerId", req.getSeeker() != null ? req.getSeeker().getId() : null);
                reqInfo.put("seekerEmail", req.getSeeker() != null ? req.getSeeker().getEmail() : null);
                reqInfo.put("createdAt", req.getCreatedAt());
                requestDetails.add(reqInfo);
            }
            result.put("requestDetails", requestDetails);
            
            // Get categories
            java.util.List<com.yair_omer.ex4.servicematch.model.Category> categories = 
                categoryRepository.findAll();
            result.put("totalCategories", categories.size());
            
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("error", e.getMessage());
            result.put("stackTrace", java.util.Arrays.toString(e.getStackTrace()));
        }
        
        return result;
    }
}