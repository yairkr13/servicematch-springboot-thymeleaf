package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.model.UserProfile;
import com.yair_omer.ex4.servicematch.repo.UserProfileRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class SimpleProfileService {

    @Autowired
    private UserProfileRepository userProfileRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public UserProfile saveProfile(User user, String phoneNumber, String location, String bio, 
                                 String skills, String website, Integer yearsOfExperience) {
        try {
            System.out.println("SimpleProfileService: Saving profile for user " + user.getId());
            
            // Find existing profile or create new one
            Optional<UserProfile> existingOpt = userProfileRepository.findByUserId(user.getId());
            UserProfile profile;
            
            if (existingOpt.isPresent()) {
                profile = existingOpt.get();
                System.out.println("SimpleProfileService: Updating existing profile");
            } else {
                profile = new UserProfile();
                profile.setUser(user);
                System.out.println("SimpleProfileService: Creating new profile");
            }
            
            // Set the data
            profile.setPhoneNumber(phoneNumber);
            profile.setLocation(location);
            profile.setBio(bio);
            profile.setSkills(skills);
            profile.setWebsite(website);
            profile.setYearsOfExperience(yearsOfExperience);
            
            // Save
            UserProfile saved = userProfileRepository.save(profile);
            System.out.println("SimpleProfileService: Successfully saved profile with ID " + saved.getUserId());
            
            return saved;
            
        } catch (Exception e) {
            System.err.println("SimpleProfileService: Error saving profile: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to save profile: " + e.getMessage(), e);
        }
    }
}