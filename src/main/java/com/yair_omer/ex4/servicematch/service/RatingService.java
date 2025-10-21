package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RatingService {
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Autowired
    private ProviderStatsService providerStatsService;
    
    public Rating createRating(Proposal proposal, User rater, User ratedUser, Rating ratingData) {
        // Check if rating already exists
        Optional<Rating> existingRating = ratingRepository.findByProposalIdAndRaterId(
            proposal.getId(), rater.getId());
        
        if (existingRating.isPresent()) {
            throw new IllegalStateException("Rating already exists for this proposal and user");
        }
        
        Rating rating = new Rating();
        rating.setProposal(proposal);
        rating.setRater(rater);
        rating.setRatedUser(ratedUser);
        rating.setScore(ratingData.getScore());
        rating.setComment(ratingData.getComment());
        rating.setQualityScore(ratingData.getQualityScore());
        rating.setCommunicationScore(ratingData.getCommunicationScore());
        rating.setTimelinessScore(ratingData.getTimelinessScore());
        rating.setProfessionalismScore(ratingData.getProfessionalismScore());
        
        Rating savedRating = ratingRepository.save(rating);
        
        // Update provider stats if the rated user is a provider
        if ("PROVIDER".equals(ratedUser.getRole())) {
            providerStatsService.updateRatingStats(ratedUser);
        }
        
        return savedRating;
    }
    
    public List<Rating> getRatingsForUser(User user) {
        return ratingRepository.findByRatedUserOrderByCreatedAtDesc(user);
    }
    
    public List<Rating> getRatingsByUser(User user) {
        return ratingRepository.findByRaterOrderByCreatedAtDesc(user);
    }
    
    public Optional<BigDecimal> getAverageRating(User user) {
        return ratingRepository.findAverageRatingByUser(user);
    }
    
    public Long getRatingCount(User user) {
        return ratingRepository.countRatingsByUser(user);
    }
    
    public RatingStats getRatingStats(User user) {
        RatingStats stats = new RatingStats();
        stats.setAverageRating(ratingRepository.findAverageRatingByUser(user).orElse(BigDecimal.ZERO));
        stats.setTotalRatings(ratingRepository.countRatingsByUser(user));
        stats.setAverageQualityScore(ratingRepository.findAverageQualityScoreByUser(user).orElse(BigDecimal.ZERO));
        stats.setAverageCommunicationScore(ratingRepository.findAverageCommunicationScoreByUser(user).orElse(BigDecimal.ZERO));
        stats.setAverageTimelinessScore(ratingRepository.findAverageTimelinessScoreByUser(user).orElse(BigDecimal.ZERO));
        stats.setAverageProfessionalismScore(ratingRepository.findAverageProfessionalismScoreByUser(user).orElse(BigDecimal.ZERO));
        return stats;
    }
    
    public boolean canUserRate(Proposal proposal, User user) {
        // User can rate if they are either the seeker or provider of the proposal
        // and the proposal is accepted/completed
        if (!ProposalStatus.ACCEPTED.equals(proposal.getStatus())) {
            return false;
        }
        
        boolean isSeeker = proposal.getServiceRequest().getSeeker().getId().equals(user.getId());
        boolean isProvider = proposal.getProvider().getId().equals(user.getId());
        
        if (!isSeeker && !isProvider) {
            return false;
        }
        
        // Check if user already rated
        return ratingRepository.findByProposalIdAndRaterId(proposal.getId(), user.getId()).isEmpty();
    }
    
    public List<Rating> getHighRatings(User user, Integer minScore) {
        return ratingRepository.findHighRatingsByUser(user, minScore);
    }
    
    // Inner class for rating statistics
    public static class RatingStats {
        private BigDecimal averageRating;
        private Long totalRatings;
        private BigDecimal averageQualityScore;
        private BigDecimal averageCommunicationScore;
        private BigDecimal averageTimelinessScore;
        private BigDecimal averageProfessionalismScore;
        
        // Getters and setters
        public BigDecimal getAverageRating() { return averageRating; }
        public void setAverageRating(BigDecimal averageRating) { this.averageRating = averageRating; }
        
        public Long getTotalRatings() { return totalRatings; }
        public void setTotalRatings(Long totalRatings) { this.totalRatings = totalRatings; }
        
        public BigDecimal getAverageQualityScore() { return averageQualityScore; }
        public void setAverageQualityScore(BigDecimal averageQualityScore) { this.averageQualityScore = averageQualityScore; }
        
        public BigDecimal getAverageCommunicationScore() { return averageCommunicationScore; }
        public void setAverageCommunicationScore(BigDecimal averageCommunicationScore) { this.averageCommunicationScore = averageCommunicationScore; }
        
        public BigDecimal getAverageTimelinessScore() { return averageTimelinessScore; }
        public void setAverageTimelinessScore(BigDecimal averageTimelinessScore) { this.averageTimelinessScore = averageTimelinessScore; }
        
        public BigDecimal getAverageProfessionalismScore() { return averageProfessionalismScore; }
        public void setAverageProfessionalismScore(BigDecimal averageProfessionalismScore) { this.averageProfessionalismScore = averageProfessionalismScore; }
    }
}