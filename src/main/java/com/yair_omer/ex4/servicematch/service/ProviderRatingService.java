package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.Application;
import com.yair_omer.ex4.servicematch.model.ProviderRating;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.ApplicationRepository;
import com.yair_omer.ex4.servicematch.repo.ProviderRatingRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProviderRatingService {

    private final ProviderRatingRepository ratingRepo;
    private final ApplicationRepository applicationRepo;
    private final UserRepository userRepo;

    public ProviderRatingService(ProviderRatingRepository ratingRepo,
                               ApplicationRepository applicationRepo,
                               UserRepository userRepo) {
        this.ratingRepo = ratingRepo;
        this.applicationRepo = applicationRepo;
        this.userRepo = userRepo;
    }

    /**
     * Rate a provider for a completed job
     */
    @Transactional
    public ProviderRating rateProvider(Long applicationId, String seekerEmail, Integer rating, String comment) {
        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        
        // Check if already rated
        if (ratingRepo.findByApplicationIdAndSeekerEmail(applicationId, seekerEmail).isPresent()) {
            throw new IllegalStateException("You have already rated this provider for this job");
        }
        
        Application application = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        
        // Validate that seeker owns the request
        if (!application.getServiceRequest().getSeeker().getEmail().equalsIgnoreCase(seekerEmail)) {
            throw new IllegalStateException("You can only rate providers for your own requests");
        }
        
        // Validate that application is approved and request is closed
        if (!application.getStatus().name().equals("APPROVED")) {
            throw new IllegalStateException("Can only rate approved providers");
        }
        
        if (!application.getServiceRequest().getStatus().name().equals("CLOSED")) {
            throw new IllegalStateException("Can only rate providers after the request is closed");
        }
        
        User seeker = userRepo.findByEmailIgnoreCase(seekerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Seeker not found"));
        
        ProviderRating providerRating = new ProviderRating(
            application, 
            seeker, 
            application.getProvider(), 
            rating, 
            comment
        );
        
        return ratingRepo.save(providerRating);
    }

    /**
     * Get all ratings for a provider
     */
    @Transactional(readOnly = true)
    public List<ProviderRating> getProviderRatings(Long providerId) {
        return ratingRepo.findByProviderId(providerId);
    }

    /**
     * Get average rating for a provider
     */
    @Transactional(readOnly = true)
    public Double getAverageRating(Long providerId) {
        Double avg = ratingRepo.getAverageRatingForProvider(providerId);
        return avg != null ? avg : 0.0;
    }

    /**
     * Get total number of ratings for a provider
     */
    @Transactional(readOnly = true)
    public Long getTotalRatings(Long providerId) {
        Long count = ratingRepo.countRatingsForProvider(providerId);
        return count != null ? count : 0L;
    }
    
    /**
     * Get applications that can be rated by a seeker
     */
    @Transactional(readOnly = true)
    public List<Application> getRateableApplications(String seekerEmail) {
        try {
            
            // Try the repository method first
            try {
                List<Application> approvedApps = applicationRepo.findBySeekerEmailAndStatus(
                    seekerEmail, 
                    com.yair_omer.ex4.servicematch.model.ApplicationStatus.APPROVED
                );
                
                // Filter for closed requests that haven't been rated yet
                List<Application> rateableApps = approvedApps.stream()
                    .filter(app -> {
                        try {
                            // Check if request is closed
                            boolean isClosed = app.getServiceRequest().getStatus() == 
                                com.yair_omer.ex4.servicematch.model.RequestStatus.CLOSED;
                            
                            // Check if not already rated
                            boolean notRated = ratingRepo.findByApplicationIdAndSeekerEmail(
                                app.getId(), seekerEmail).isEmpty();
                            
                            return isClosed && notRated;
                        } catch (Exception filterException) {
                            System.err.println("ERROR filtering application " + app.getId() + ": " + filterException.getMessage());
                            return false; // Skip this application if there's an error
                        }
                    })
                    .collect(Collectors.toList());
                return rateableApps;
                
            } catch (Exception repositoryException) {
                System.err.println("ERROR with repository query, using fallback: " + repositoryException.getMessage());
                repositoryException.printStackTrace();
                
                // Ultimate fallback: return empty list
                return List.of();
            }
            
        } catch (Exception e) {
            System.err.println("ERROR in getRateableApplications: " + e.getMessage());
            e.printStackTrace();
            return List.of(); // Return empty list instead of throwing
        }
    }
    
    /**
     * Check if seeker can rate a specific application
     */
    @Transactional(readOnly = true)
    public boolean canRateApplication(Long applicationId, String seekerEmail) {
        try {
            Application application = applicationRepo.findById(applicationId)
                    .orElse(null);
            
            if (application == null) return false;
            
            // Check ownership, status, and no existing rating
            return application.getServiceRequest().getSeeker().getEmail().equalsIgnoreCase(seekerEmail) &&
                   application.getStatus().name().equals("APPROVED") &&
                   application.getServiceRequest().getStatus().name().equals("CLOSED") &&
                   ratingRepo.findByApplicationIdAndSeekerEmail(applicationId, seekerEmail).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Get rating statistics for display
     */
    @Transactional(readOnly = true)
    public RatingStats getRatingStats(Long providerId) {
        Double average = getAverageRating(providerId);
        Long total = getTotalRatings(providerId);
        
        return new RatingStats(average, total);
    }
    
    /**
     * Simple rating statistics class
     */
    public static class RatingStats {
        private final Double averageRating;
        private final Long totalRatings;
        
        public RatingStats(Double averageRating, Long totalRatings) {
            this.averageRating = averageRating != null ? averageRating : 0.0;
            this.totalRatings = totalRatings != null ? totalRatings : 0L;
        }
        
        public Double getAverageRating() {
            return averageRating;
        }
        
        public Long getTotalRatings() {
            return totalRatings;
        }
        
        public String getStarDisplay() {
            if (averageRating == 0.0) return "No ratings yet";
            return String.format("%.1f ★ (%d reviews)", averageRating, totalRatings);
        }
    }
}