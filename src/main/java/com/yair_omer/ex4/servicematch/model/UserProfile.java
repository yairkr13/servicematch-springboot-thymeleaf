package com.yair_omer.ex4.servicematch.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_profiles")
public class UserProfile {
    
    @Id
    private Long userId;
    
    @OneToOne(fetch = FetchType.EAGER)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    
    @Size(max = 1000)
    @Column(name = "bio", length = 1000)
    private String bio;
    
    @Size(max = 200)
    @Column(name = "location", length = 200)
    private String location;
    
    @Size(max = 100)
    @Column(name = "phone_number", length = 100)
    private String phoneNumber;
    
    @Size(max = 500)
    @Column(name = "skills", length = 500)
    private String skills; // Comma-separated for providers
    
    @Size(max = 200)
    @Column(name = "website", length = 200)
    private String website;
    
    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Size(max = 500)
    @Column(name = "profile_picture_path", length = 500)
    private String profilePicturePath;
    
    @Size(max = 255)
    @Column(name = "profile_picture_original_name", length = 255)
    private String profilePictureOriginalName;
    
    // For providers - categories they specialize in
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "provider_categories",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> specializedCategories = new ArrayList<>();
    
    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        System.out.println("@PrePersist called for user profile, setting timestamps to: " + now);
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }
    
    @PreUpdate
    void onUpdate() {
        LocalDateTime now = LocalDateTime.now();
        System.out.println("@PreUpdate called for user profile, setting updatedAt to: " + now);
        updatedAt = now;
    }
    
    // Getters and setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    public String getBio() { return bio; }
    public void setBio(String bio) { 
        this.bio = (bio == null || bio.trim().isEmpty()) ? null : bio.trim(); 
    }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { 
        this.location = (location == null || location.trim().isEmpty()) ? null : location.trim(); 
    }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { 
        this.phoneNumber = (phoneNumber == null || phoneNumber.trim().isEmpty()) ? null : phoneNumber.trim(); 
    }
    
    public String getSkills() { return skills; }
    public void setSkills(String skills) { 
        this.skills = (skills == null || skills.trim().isEmpty()) ? null : skills.trim(); 
    }
    
    public String getWebsite() { return website; }
    public void setWebsite(String website) { 
        this.website = (website == null || website.trim().isEmpty()) ? null : website.trim(); 
    }
    
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    
    public List<Category> getSpecializedCategories() { return specializedCategories; }
    public void setSpecializedCategories(List<Category> specializedCategories) { 
        this.specializedCategories = specializedCategories; 
    }
    
    public String getProfilePicturePath() { return profilePicturePath; }
    public void setProfilePicturePath(String profilePicturePath) { 
        this.profilePicturePath = (profilePicturePath == null || profilePicturePath.trim().isEmpty()) ? null : profilePicturePath.trim(); 
    }
    
    public String getProfilePictureOriginalName() { return profilePictureOriginalName; }
    public void setProfilePictureOriginalName(String profilePictureOriginalName) { 
        this.profilePictureOriginalName = (profilePictureOriginalName == null || profilePictureOriginalName.trim().isEmpty()) ? null : profilePictureOriginalName.trim(); 
    }
}