package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.model.UserProfile;
import com.yair_omer.ex4.servicematch.repo.UserProfileRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserProfileService {
    
    @Autowired
    private UserProfileRepository userProfileRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FileUploadService fileUploadService;
    
    @Transactional(readOnly = true)
    public Optional<UserProfile> findByUserId(Long userId) {
        try {
            // First try with JOIN FETCH to properly load categories
            Optional<UserProfile> profileOpt = userProfileRepository.findByUserIdWithCategories(userId);
            if (profileOpt.isPresent()) {
                return profileOpt;
            }
            
            // Fallback to regular query if JOIN FETCH fails
            profileOpt = userProfileRepository.findByUserId(userId);
            if (profileOpt.isPresent()) {
                UserProfile profile = profileOpt.get();
                // Ensure categories are initialized
                try {
                    if (profile.getSpecializedCategories() != null) {
                        profile.getSpecializedCategories().size(); // Force initialization
                    }
                } catch (Exception e) {
                    System.err.println("Warning: Could not load specialized categories for user " + userId + ": " + e.getMessage());
                    // Set empty list if categories can't be loaded
                    profile.setSpecializedCategories(new ArrayList<>());
                }
            }
            return profileOpt;
        } catch (Exception e) {
            System.err.println("Error finding profile for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }
    
    @Transactional
    public UserProfile createOrUpdateProfile(User user, UserProfile profileData) {
        try {
            // Validate input parameters
            if (user == null) {
                throw new IllegalArgumentException("User cannot be null");
            }
            if (user.getId() == null) {
                throw new IllegalArgumentException("User ID cannot be null");
            }
            
            System.out.println("Creating/updating profile for user ID: " + user.getId() + ", email: " + user.getEmail());
            
            // Verify user exists in database
            if (!userRepository.existsById(user.getId())) {
                throw new IllegalArgumentException("User with ID " + user.getId() + " does not exist in database");
            }
            
            // Validate input data before processing
            validateProfileData(profileData);
            
            // Try to find existing profile first
            Optional<UserProfile> existingProfileOpt = userProfileRepository.findByUserId(user.getId());
            UserProfile profile;
            
            if (existingProfileOpt.isPresent()) {
                // Update existing profile
                System.out.println("Updating existing profile for user " + user.getId());
                profile = existingProfileOpt.get();
                // Ensure the user reference is set correctly
                if (profile.getUser() == null) {
                    profile.setUser(user);
                }
            } else {
                // Create new profile
                System.out.println("Creating new profile for user " + user.getId());
                profile = new UserProfile();
                profile.setUser(user);
                // Don't set userId explicitly - let @MapsId handle it
                
                // Initialize empty categories list for new profiles
                profile.setSpecializedCategories(new ArrayList<>());
            }
            
            // Update all fields with proper null handling
            profile.setBio(profileData.getBio());
            profile.setLocation(profileData.getLocation());
            profile.setPhoneNumber(profileData.getPhoneNumber());
            profile.setSkills(profileData.getSkills());
            profile.setWebsite(profileData.getWebsite());
            profile.setYearsOfExperience(profileData.getYearsOfExperience());
            
            // Handle specialized categories safely - skip for now to avoid complexity
            if (profileData.getSpecializedCategories() != null && !profileData.getSpecializedCategories().isEmpty()) {
                try {
                    profile.setSpecializedCategories(new ArrayList<>(profileData.getSpecializedCategories()));
                } catch (Exception e) {
                    System.out.println("Warning: Could not set specialized categories: " + e.getMessage());
                    profile.setSpecializedCategories(new ArrayList<>());
                }
            } else {
                profile.setSpecializedCategories(new ArrayList<>());
            }
            
            // Save the profile
            System.out.println("Attempting to save profile for user " + user.getId());
            System.out.println("Profile data - Phone: " + profile.getPhoneNumber() + ", Location: " + profile.getLocation());
            System.out.println("Profile timestamps - Created: " + profile.getCreatedAt() + ", Updated: " + profile.getUpdatedAt());
            
            UserProfile savedProfile = userProfileRepository.save(profile);
            System.out.println("Successfully saved profile for user " + user.getId() + " with ID: " + savedProfile.getUserId());
            
            return savedProfile;
            
        } catch (DataIntegrityViolationException e) {
            System.err.println("Data integrity violation saving profile for user " + user.getId() + ": " + e.getMessage());
            e.printStackTrace();
            throw new IllegalArgumentException("Invalid data provided. Please check your input and try again.", e);
        } catch (DataAccessException e) {
            System.err.println("Database access error saving profile for user " + user.getId() + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Database error occurred. Please try again later.", e);
        } catch (Exception e) {
            System.err.println("Unexpected error saving profile for user " + user.getId() + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("An unexpected error occurred while saving your profile. Please try again.", e);
        }
    }
    
    private void validateProfileData(UserProfile profileData) {
        if (profileData == null) {
            throw new IllegalArgumentException("Profile data cannot be null");
        }
        
        // Validate phone number format if provided
        if (profileData.getPhoneNumber() != null && !profileData.getPhoneNumber().trim().isEmpty()) {
            String phoneNumber = profileData.getPhoneNumber().trim();
            if (phoneNumber.length() > 100) {
                throw new IllegalArgumentException("Phone number cannot exceed 100 characters");
            }
        }
        
        // Validate location if provided
        if (profileData.getLocation() != null && !profileData.getLocation().trim().isEmpty()) {
            String location = profileData.getLocation().trim();
            if (location.length() > 200) {
                throw new IllegalArgumentException("Location cannot exceed 200 characters");
            }
        }
        
        // Validate bio if provided
        if (profileData.getBio() != null && profileData.getBio().length() > 1000) {
            throw new IllegalArgumentException("Bio cannot exceed 1000 characters");
        }
        
        // Validate website if provided
        if (profileData.getWebsite() != null && !profileData.getWebsite().trim().isEmpty()) {
            String website = profileData.getWebsite().trim();
            if (website.length() > 200) {
                throw new IllegalArgumentException("Website cannot exceed 200 characters");
            }
        }
        
        // Validate skills if provided
        if (profileData.getSkills() != null && profileData.getSkills().length() > 500) {
            throw new IllegalArgumentException("Skills cannot exceed 500 characters");
        }
        
        // Validate years of experience if provided
        if (profileData.getYearsOfExperience() != null) {
            if (profileData.getYearsOfExperience() < 0 || profileData.getYearsOfExperience() > 50) {
                throw new IllegalArgumentException("Years of experience must be between 0 and 50");
            }
        }
    }
    
    public List<UserProfile> findProvidersByLocation(String location) {
        return userProfileRepository.findProvidersByLocation(location);
    }
    
    public List<UserProfile> findProvidersBySkill(String skill) {
        return userProfileRepository.findBySkillsContaining(skill);
    }
    
    public List<UserProfile> findProvidersByCategory(Category category) {
        return userProfileRepository.findBySpecializedCategory(category);
    }
    
    public List<UserProfile> findExperiencedProviders(Integer minYears) {
        return userProfileRepository.findByMinimumExperience(minYears);
    }
    
    @Transactional
    public UserProfile getOrCreateProfile(User user) {
        Optional<UserProfile> existingProfile = userProfileRepository.findByUserId(user.getId());
        if (existingProfile.isPresent()) {
            return existingProfile.get();
        }
        
        try {
            UserProfile newProfile = new UserProfile();
            newProfile.setUser(user);
            // Don't set userId explicitly - let @MapsId handle it
            return userProfileRepository.save(newProfile);
        } catch (Exception e) {
            // If there's a concurrency issue, try to fetch again
            return userProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Could not create or find profile for user " + user.getId()));
        }
    }
    
    @Transactional
    public void deleteProfile(Long userId) {
        userProfileRepository.deleteById(userId);
    }
    
    @Transactional
    public void updateProfilePicture(Long userId, MultipartFile file) throws IOException {
        // Get or create profile safely
        UserProfile profile = getOrCreateProfile(userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found")));
        
        // Delete old profile picture if exists
        if (profile.getProfilePicturePath() != null) {
            fileUploadService.deleteProfilePicture(profile.getProfilePicturePath());
        }
        
        // Save new profile picture
        String relativePath = fileUploadService.saveProfilePicture(file);
        profile.setProfilePicturePath(relativePath);
        profile.setProfilePictureOriginalName(file.getOriginalFilename());
        
        userProfileRepository.save(profile);
    }
    
    @Transactional
    public void deleteProfilePicture(Long userId) {
        Optional<UserProfile> profileOpt = userProfileRepository.findByUserId(userId);
        if (profileOpt.isEmpty()) {
            return; // No profile exists, nothing to delete
        }
        
        UserProfile profile = profileOpt.get();
        
        // Delete file from filesystem
        if (profile.getProfilePicturePath() != null) {
            fileUploadService.deleteProfilePicture(profile.getProfilePicturePath());
        }
        
        // Clear database fields
        profile.setProfilePicturePath(null);
        profile.setProfilePictureOriginalName(null);
        
        userProfileRepository.save(profile);
    }
}