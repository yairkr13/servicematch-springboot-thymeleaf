package com.yair_omer.ex4.servicematch.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public class UserProfileDto {
    
    @Size(max = 1000, message = "Bio cannot exceed 1000 characters")
    private String bio;
    
    @Size(max = 200, message = "Address cannot exceed 200 characters")
    private String location;
    
    @Size(max = 100, message = "Phone number cannot exceed 100 characters")
    private String phoneNumber;
    
    @Size(max = 500, message = "Skills cannot exceed 500 characters")
    private String skills;
    
    @Size(max = 200, message = "Website cannot exceed 200 characters")
    private String website;
    
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 50, message = "Years of experience cannot exceed 50")
    private Integer yearsOfExperience;
    
    private List<Long> specializedCategoryIds;
    
    // Getters and setters
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    
    public List<Long> getSpecializedCategoryIds() { return specializedCategoryIds; }
    public void setSpecializedCategoryIds(List<Long> specializedCategoryIds) { this.specializedCategoryIds = specializedCategoryIds; }
}