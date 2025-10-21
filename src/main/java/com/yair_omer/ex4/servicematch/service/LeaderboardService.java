package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LeaderboardService {
    
    private final UserRepository userRepository;
    private final ProviderRatingService ratingService;
    private final UserProfileService userProfileService;
    
    public LeaderboardService(UserRepository userRepository, ProviderRatingService ratingService, UserProfileService userProfileService) {
        this.userRepository = userRepository;
        this.ratingService = ratingService;
        this.userProfileService = userProfileService;
    }
    
    @Transactional(readOnly = true)
    public List<ProviderLeaderboardEntry> getTopProviders() {
        // Get all providers
        List<User> providers = userRepository.findByRole("PROVIDER");
        
        // Convert to leaderboard entries with ratings
        return providers.stream()
                .map(provider -> {
                    var stats = ratingService.getRatingStats(provider.getId());
                    
                    // Get profile picture path
                    String profilePicturePath = null;
                    try {
                        var profile = userProfileService.findByUserId(provider.getId());
                        if (profile.isPresent()) {
                            profilePicturePath = profile.get().getProfilePicturePath();
                        }
                    } catch (Exception e) {
                        // Ignore profile loading errors
                    }
                    
                    return new ProviderLeaderboardEntry(
                        provider.getId(),
                        provider.getFirstName() + " " + provider.getLastName(),
                        provider.getEmail(),
                        stats.getAverageRating(),
                        stats.getTotalRatings(),
                        profilePicturePath
                    );
                })
                // Include ALL providers, even those without ratings
                .sorted((a, b) -> {
                    // Providers with ratings come first, sorted by rating
                    if (a.getTotalRatings() > 0 && b.getTotalRatings() == 0) return -1;
                    if (a.getTotalRatings() == 0 && b.getTotalRatings() > 0) return 1;
                    
                    // Both have ratings - sort by average rating (descending), then by total ratings (descending)
                    if (a.getTotalRatings() > 0 && b.getTotalRatings() > 0) {
                        int ratingCompare = Double.compare(b.getAverageRating(), a.getAverageRating());
                        if (ratingCompare != 0) return ratingCompare;
                        return Long.compare(b.getTotalRatings(), a.getTotalRatings());
                    }
                    
                    // Both have no ratings - sort alphabetically by name
                    return a.getName().compareToIgnoreCase(b.getName());
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Leaderboard entry for a provider
     */
    public static class ProviderLeaderboardEntry {
        private final Long providerId;
        private final String name;
        private final String email;
        private final Double averageRating;
        private final Long totalRatings;
        private final String profilePicturePath;
        
        public ProviderLeaderboardEntry(Long providerId, String name, String email, 
                                      Double averageRating, Long totalRatings, String profilePicturePath) {
            this.providerId = providerId;
            this.name = name;
            this.email = email;
            this.averageRating = averageRating;
            this.totalRatings = totalRatings;
            this.profilePicturePath = profilePicturePath;
        }
        
        public Long getProviderId() {
            return providerId;
        }
        
        public String getName() {
            return name;
        }
        
        public String getEmail() {
            return email;
        }
        
        public Double getAverageRating() {
            return averageRating;
        }
        
        public Long getTotalRatings() {
            return totalRatings;
        }
        
        public String getStarDisplay() {
            return totalRatings > 0 ? String.format("%.1f", averageRating) : "N/A";
        }
        
        public int getFullStars() {
            return totalRatings > 0 ? (int) Math.floor(averageRating) : 0;
        }
        
        public boolean hasHalfStar() {
            return totalRatings > 0 && (averageRating - Math.floor(averageRating)) >= 0.5;
        }
        
        public boolean hasRatings() {
            return totalRatings > 0;
        }
        
        public String getProfilePicturePath() {
            return profilePicturePath;
        }
    }
}