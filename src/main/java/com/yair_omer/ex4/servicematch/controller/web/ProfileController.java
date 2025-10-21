package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.dto.UserProfileDto;
import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.model.UserProfile;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import com.yair_omer.ex4.servicematch.service.SessionService;
import com.yair_omer.ex4.servicematch.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    
    @Autowired
    private UserProfileService userProfileService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private SessionService sessionService;
    

    
    @GetMapping
    public String viewOwnProfile(Authentication auth, Model model) {
        try {
            // Get current user
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Get profile data safely
            UserProfile profile = null;
            try {
                Optional<UserProfile> profileOpt = userProfileService.findByUserId(currentUser.getId());
                if (profileOpt.isPresent()) {
                    profile = profileOpt.get();
                } else {
                    // Create empty profile for display
                    profile = new UserProfile();
                    profile.setUserId(currentUser.getId());
                    profile.setUser(currentUser);
                }
            } catch (Exception e) {
                System.err.println("Error loading own profile: " + e.getMessage());
                // Create empty profile for display
                profile = new UserProfile();
                profile.setUserId(currentUser.getId());
                profile.setUser(currentUser);
            }
            
            // Add basic attributes
            model.addAttribute("user", currentUser);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("profile", profile);
            model.addAttribute("isOwnProfile", true);
            
            return "profile/profileView";
            
        } catch (Exception e) {
            System.err.println("ERROR in viewOwnProfile: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("errorMessage", "An error occurred while loading your profile");
            return "error/500";
        }
    }
    
    @GetMapping("/{userId}")
    public String viewProfile(@PathVariable Long userId, Model model, Authentication auth) {
        try {

            
            // Step 1: Find the target user
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                System.err.println("ERROR: User not found with ID: " + userId);
                return "redirect:/leaderboard?error=User+not+found";
            }

            
            // Step 2: Get current user
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
            if (currentUser == null) {
                System.err.println("ERROR: Current user not found: " + auth.getName());
                return "redirect:/login";
            }

            
            // Step 3: Create minimal model attributes
            model.addAttribute("user", user);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("isOwnProfile", currentUser.getId().equals(userId));
            
            // Step 4: Try to get profile, but don't fail if it doesn't exist
            UserProfile profile = new UserProfile();
            profile.setUserId(userId);
            profile.setUser(user);
            
            try {
                Optional<UserProfile> existingProfile = userProfileService.findByUserId(userId);
                if (existingProfile.isPresent()) {
                    profile = existingProfile.get();
                } else {
                }
            } catch (Exception e) {
                System.err.println("Warning: Could not load profile, using empty one: " + e.getMessage());
            }
            
            model.addAttribute("profile", profile);
            

            return "profile/profileViewSimple";
            
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR in viewProfile for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            // Redirect based on current user role if possible
            try {
                User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null);
                if (currentUser != null && "SEEKER".equals(currentUser.getRole())) {
                    return "redirect:/leaderboard?error=Profile+error";
                } else if (currentUser != null && "PROVIDER".equals(currentUser.getRole())) {
                    return "redirect:/browse?error=Profile+error";
                }
            } catch (Exception ex) {
                // Ignore and use default
            }
            return "redirect:/?error=Profile+error";
        }
    }
    
    @GetMapping("/edit")
    public String editProfile(Authentication auth, Model model) {
        try {
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
            
            // Prevent admin users from editing their profile
            if ("ADMIN".equals(currentUser.getRole())) {
                return "redirect:/profile";
            }
            
            // Get profile data safely
            UserProfile profile = null;
            try {
                Optional<UserProfile> profileOpt = userProfileService.findByUserId(currentUser.getId());
                if (profileOpt.isPresent()) {
                    profile = profileOpt.get();
                } else {
                    // Create empty profile for editing
                    profile = new UserProfile();
                    profile.setUserId(currentUser.getId());
                    profile.setUser(currentUser);
                }
            } catch (Exception e) {
                System.err.println("Error loading profile for editing: " + e.getMessage());
                // Create empty profile for editing
                profile = new UserProfile();
                profile.setUserId(currentUser.getId());
                profile.setUser(currentUser);
            }
            
            // Create DTO from profile
            UserProfileDto profileDto = new UserProfileDto();
            profileDto.setBio(profile.getBio());
            profileDto.setLocation(profile.getLocation());
            profileDto.setPhoneNumber(profile.getPhoneNumber());
            profileDto.setSkills(profile.getSkills());
            profileDto.setWebsite(profile.getWebsite());
            profileDto.setYearsOfExperience(profile.getYearsOfExperience());
            
            // Handle categories safely
            if (profile.getSpecializedCategories() != null && !profile.getSpecializedCategories().isEmpty()) {
                try {
                    profileDto.setSpecializedCategoryIds(
                        profile.getSpecializedCategories().stream()
                            .filter(category -> category != null)
                            .map(Category::getId)
                            .collect(Collectors.toList())
                    );
                } catch (Exception e) {
                    // Leave categories empty if there's an error
                    profileDto.setSpecializedCategoryIds(new ArrayList<>());
                }
            }
            
            model.addAttribute("profileDto", profileDto);
            model.addAttribute("profile", profile);
            model.addAttribute("user", currentUser);
            
            // Get categories safely
            try {
                model.addAttribute("categories", categoryRepository.findAll());
            } catch (Exception e) {
                model.addAttribute("categories", new ArrayList<>());
            }
            
            return "profile/profileEdit";
            
        } catch (Exception e) {
            System.err.println("ERROR in editProfile: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/profile";
        }
    }
    
    @PostMapping("/edit")
    public String updateProfile(@Valid @ModelAttribute UserProfileDto profileDto,
                              BindingResult result,
                              Authentication auth,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        
        try {
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();
            
            // Prevent admin users from updating their profile
            if ("ADMIN".equals(currentUser.getRole())) {
                return "redirect:/profile";
            }
            
            if (result.hasErrors()) {
                model.addAttribute("user", currentUser);
                // Re-get profile for display
                try {
                    Optional<UserProfile> profileOpt = userProfileService.findByUserId(currentUser.getId());
                    model.addAttribute("profile", profileOpt.orElse(new UserProfile()));
                } catch (Exception e) {
                    model.addAttribute("profile", new UserProfile());
                }
                try {
                    model.addAttribute("categories", categoryRepository.findAll());
                } catch (Exception e) {
                    model.addAttribute("categories", new ArrayList<>());
                }
                return "profile/profileEdit";
            }
            
            // Additional server-side validation
            String validationError = validateProfileInput(profileDto, currentUser.getRole());
            if (validationError != null) {
                System.err.println("Validation error: " + validationError);
                model.addAttribute("errorMessage", validationError);
                model.addAttribute("user", currentUser);
                // Re-get profile for display
                try {
                    Optional<UserProfile> profileOpt = userProfileService.findByUserId(currentUser.getId());
                    model.addAttribute("profile", profileOpt.orElse(new UserProfile()));
                } catch (Exception e) {
                    model.addAttribute("profile", new UserProfile());
                }
                try {
                    model.addAttribute("categories", categoryRepository.findAll());
                } catch (Exception e) {
                    model.addAttribute("categories", new ArrayList<>());
                }
                return "profile/profileEdit";
            }
            
            // Convert DTO to entity
            System.out.println("Converting DTO to entity for user: " + currentUser.getId() + " (Role: " + currentUser.getRole() + ")");
            System.out.println("DTO data - Phone: '" + profileDto.getPhoneNumber() + "', Location: '" + profileDto.getLocation() + "'");
            
            UserProfile profileData = new UserProfile();
            
            // Safely set fields, handling null/empty values
            profileData.setBio(profileDto.getBio() != null ? profileDto.getBio().trim() : null);
            profileData.setLocation(profileDto.getLocation() != null ? profileDto.getLocation().trim() : null);
            profileData.setPhoneNumber(profileDto.getPhoneNumber() != null ? profileDto.getPhoneNumber().trim() : null);
            profileData.setSkills(profileDto.getSkills() != null ? profileDto.getSkills().trim() : null);
            profileData.setWebsite(profileDto.getWebsite() != null ? profileDto.getWebsite().trim() : null);
            profileData.setYearsOfExperience(profileDto.getYearsOfExperience());
            
            // Convert empty strings to null to avoid database issues
            if (profileData.getBio() != null && profileData.getBio().isEmpty()) profileData.setBio(null);
            if (profileData.getLocation() != null && profileData.getLocation().isEmpty()) profileData.setLocation(null);
            if (profileData.getPhoneNumber() != null && profileData.getPhoneNumber().isEmpty()) profileData.setPhoneNumber(null);
            if (profileData.getSkills() != null && profileData.getSkills().isEmpty()) profileData.setSkills(null);
            if (profileData.getWebsite() != null && profileData.getWebsite().isEmpty()) profileData.setWebsite(null);
            
            // Handle specialized categories for providers
            if ("PROVIDER".equals(currentUser.getRole()) && profileDto.getSpecializedCategoryIds() != null) {
                try {
                    List<Category> categories = categoryRepository.findAllById(profileDto.getSpecializedCategoryIds());
                    profileData.setSpecializedCategories(categories);
                } catch (Exception e) {
                    System.err.println("Error loading categories: " + e.getMessage());
                    profileData.setSpecializedCategories(new ArrayList<>());
                }
            }
            
            // Save the profile
            try {
                System.out.println("Attempting to save profile for user: " + currentUser.getId());
                UserProfile savedProfile = userProfileService.createOrUpdateProfile(currentUser, profileData);
                System.out.println("Profile saved successfully for user: " + currentUser.getId());
                
                redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
                return "redirect:/profile";
            } catch (Exception saveException) {
                System.err.println("Error saving profile: " + saveException.getMessage());
                saveException.printStackTrace();
                
                // Return to edit page with error
                model.addAttribute("errorMessage", "Failed to save profile: " + saveException.getMessage());
                model.addAttribute("user", currentUser);
                // Re-get profile for display
                try {
                    Optional<UserProfile> profileOpt = userProfileService.findByUserId(currentUser.getId());
                    model.addAttribute("profile", profileOpt.orElse(new UserProfile()));
                } catch (Exception e) {
                    model.addAttribute("profile", new UserProfile());
                }
                try {
                    model.addAttribute("categories", categoryRepository.findAll());
                } catch (Exception ex) {
                    model.addAttribute("categories", new ArrayList<>());
                }
                return "profile/profileEdit";
            }
            
        } catch (IllegalArgumentException e) {
            // Handle validation errors specifically
            System.err.println("Validation error in updateProfile: " + e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("user", userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null));
            try {
                model.addAttribute("categories", categoryRepository.findAll());
            } catch (Exception ex) {
                model.addAttribute("categories", new ArrayList<>());
            }
            return "profile/profileEdit";
        } catch (RuntimeException e) {
            // Handle service layer runtime exceptions
            System.err.println("Service error in updateProfile: " + e.getMessage());
            String errorMessage = e.getMessage();
            if (errorMessage == null || errorMessage.isEmpty()) {
                errorMessage = "An error occurred while updating your profile.";
            }
            
            // Check if we should stay on the edit page or redirect
            if (errorMessage.contains("Invalid data") || errorMessage.contains("check your input")) {
                model.addAttribute("errorMessage", errorMessage);
                model.addAttribute("user", userRepository.findByEmailIgnoreCase(auth.getName()).orElse(null));
                try {
                    model.addAttribute("categories", categoryRepository.findAll());
                } catch (Exception ex) {
                    model.addAttribute("categories", new ArrayList<>());
                }
                return "profile/profileEdit";
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
                return "redirect:/profile/edit";
            }
        } catch (Exception e) {
            System.err.println("Unexpected error in updateProfile: " + e.getMessage());
            e.printStackTrace();
            
            // Provide more specific error message based on the exception
            String errorMessage = "An unexpected error occurred while updating your profile.";
            if (e.getMessage() != null) {
                if (e.getMessage().contains("constraint")) {
                    errorMessage = "Invalid data provided. Please check your input and try again.";
                } else if (e.getMessage().contains("timeout")) {
                    errorMessage = "Request timed out. Please try again.";
                } else if (e.getMessage().contains("database")) {
                    errorMessage = "Database error occurred. Please try again later.";
                }
            }
            
            redirectAttributes.addFlashAttribute("errorMessage", errorMessage);
            return "redirect:/profile/edit";
        }
    }
    
    private String validateProfileInput(UserProfileDto profileDto, String userRole) {
        // Apply Seeker-specific validation only for SEEKER users
        if ("SEEKER".equals(userRole)) {
            // Validate phone number format for Seekers
            if (profileDto.getPhoneNumber() != null && !profileDto.getPhoneNumber().trim().isEmpty()) {
                String phoneNumber = profileDto.getPhoneNumber().trim();
                if (phoneNumber.length() > 100) {
                    return "Phone number cannot exceed 100 characters.";
                }
                
                // New validation: 5-15 digits with optional + and - symbols
                if (!phoneNumber.matches("^[+]?[0-9\\-]{5,15}$")) {
                    return "Phone number must be 5-15 digits and can only contain +, -, and numbers.";
                }
                
                // Count actual digits (excluding + and -)
                String digitsOnly = phoneNumber.replaceAll("[+\\-]", "");
                if (digitsOnly.length() < 5 || digitsOnly.length() > 15) {
                    return "Phone number must contain 5-15 digits.";
                }
            }
            
            // Validate address for Seekers
            if (profileDto.getLocation() != null && !profileDto.getLocation().trim().isEmpty()) {
                String location = profileDto.getLocation().trim();
                if (location.length() < 3) {
                    return "Address must be at least 3 characters long.";
                }
                if (location.length() > 200) {
                    return "Address cannot exceed 200 characters.";
                }
                
                // New validation: English letters, numbers, spaces, and common symbols only
                if (!location.matches("^[a-zA-Z0-9\\s\\-,\\.#]*$")) {
                    return "Address can only contain English letters, numbers, spaces, and symbols (-, , . #).";
                }
            }
        } else if ("PROVIDER".equals(userRole)) {
            // For PROVIDER users, apply the same phone number validation as Seekers
            if (profileDto.getPhoneNumber() != null && !profileDto.getPhoneNumber().trim().isEmpty()) {
                String phoneNumber = profileDto.getPhoneNumber().trim();
                if (phoneNumber.length() > 100) {
                    return "Phone number cannot exceed 100 characters.";
                }
                
                // Same validation as Seekers: 5-15 digits with optional + and - symbols
                if (!phoneNumber.matches("^[+]?[0-9\\-]{5,15}$")) {
                    return "Phone number must be 5-15 digits and can only contain +, -, and numbers.";
                }
                
                // Count actual digits (excluding + and -)
                String digitsOnly = phoneNumber.replaceAll("[+\\-]", "");
                if (digitsOnly.length() < 5 || digitsOnly.length() > 15) {
                    return "Phone number must contain 5-15 digits.";
                }
            }
            
            // Basic location validation for providers
            if (profileDto.getLocation() != null && !profileDto.getLocation().trim().isEmpty()) {
                String location = profileDto.getLocation().trim();
                if (location.length() > 200) {
                    return "Address cannot exceed 200 characters.";
                }
            }
        }
        
        // Validate bio
        if (profileDto.getBio() != null && profileDto.getBio().length() > 1000) {
            return "Bio cannot exceed 1000 characters.";
        }
        
        // Validate website
        if (profileDto.getWebsite() != null && !profileDto.getWebsite().trim().isEmpty()) {
            String website = profileDto.getWebsite().trim();
            if (website.length() > 200) {
                return "Website URL cannot exceed 200 characters.";
            }
            // Basic URL format validation
            if (!website.matches("^https?://.*") && !website.matches("^www\\..*")) {
                return "Website must be a valid URL (starting with http://, https://, or www.).";
            }
        }
        
        // Validate skills
        if (profileDto.getSkills() != null && profileDto.getSkills().length() > 500) {
            return "Skills cannot exceed 500 characters.";
        }
        
        // Validate years of experience
        if (profileDto.getYearsOfExperience() != null) {
            if (profileDto.getYearsOfExperience() < 0) {
                return "Years of experience cannot be negative.";
            }
            if (profileDto.getYearsOfExperience() > 50) {
                return "Years of experience cannot exceed 50 years.";
            }
        }
        
        return null; // No validation errors
    }
    
    @PostMapping("/picture")
    public String uploadProfilePicture(@RequestParam("file") MultipartFile file,
                                     Authentication auth,
                                     RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Validate user permissions
            if (currentUser.getBanned()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Account is banned");
                return "redirect:/profile";
            }
            
            userProfileService.updateProfilePicture(currentUser.getId(), file);
            redirectAttributes.addFlashAttribute("successMessage", "Profile picture updated successfully!");
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to upload image. Please try again.");
        } catch (Exception e) {
            System.err.println("Error uploading profile picture: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred");
        }
        
        return "redirect:/profile";
    }
    
    @DeleteMapping("/picture")
    public ResponseEntity<String> deleteProfilePicture(Authentication auth) {
        try {
            User currentUser = userRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Validate user permissions
            if (currentUser.getBanned()) {
                return ResponseEntity.badRequest().body("Account is banned");
            }
            
            userProfileService.deleteProfilePicture(currentUser.getId());
            return ResponseEntity.ok("Profile picture deleted successfully");
            
        } catch (Exception e) {
            System.err.println("Error deleting profile picture: " + e.getMessage());
            return ResponseEntity.status(500).body("An unexpected error occurred");
        }
    }
}