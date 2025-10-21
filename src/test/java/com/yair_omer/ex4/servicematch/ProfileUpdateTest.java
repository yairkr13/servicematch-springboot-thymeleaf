package com.yair_omer.ex4.servicematch;

import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.model.UserProfile;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import com.yair_omer.ex4.servicematch.service.UserProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ProfileUpdateTest {

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testProfileCreationAndUpdate() {
        // Find a test user (assuming there's at least one seeker in the test data)
        User testUser = userRepository.findByRole("SEEKER").stream().findFirst().orElse(null);
        assertNotNull(testUser, "Test user should exist");

        // Create profile data
        UserProfile profileData = new UserProfile();
        profileData.setPhoneNumber("555-123-4567");
        profileData.setLocation("123 Test Street");

        // Test profile creation
        UserProfile savedProfile = userProfileService.createOrUpdateProfile(testUser, profileData);
        assertNotNull(savedProfile);
        assertEquals("555-123-4567", savedProfile.getPhoneNumber());
        assertEquals("123 Test Street", savedProfile.getLocation());

        // Test profile update
        profileData.setPhoneNumber("555-987-6543");
        profileData.setLocation("456 Updated Avenue");

        UserProfile updatedProfile = userProfileService.createOrUpdateProfile(testUser, profileData);
        assertNotNull(updatedProfile);
        assertEquals("555-987-6543", updatedProfile.getPhoneNumber());
        assertEquals("456 Updated Avenue", updatedProfile.getLocation());
    }

    @Test
    public void testProfileValidation() {
        User testUser = userRepository.findByRole("SEEKER").stream().findFirst().orElse(null);
        assertNotNull(testUser, "Test user should exist");

        // Test with invalid data (too long phone number)
        UserProfile profileData = new UserProfile();
        profileData.setPhoneNumber("a".repeat(101)); // Exceeds 100 character limit

        assertThrows(IllegalArgumentException.class, () -> {
            userProfileService.createOrUpdateProfile(testUser, profileData);
        });
    }
}