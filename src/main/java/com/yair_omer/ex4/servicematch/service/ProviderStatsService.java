package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProviderStatsService {
    
    @Autowired
    private ProviderStatsRepository providerStatsRepository;
    
    @Autowired
    private RatingRepository ratingRepository;
    
    @Autowired
    private ProposalRepository proposalRepository;
    
    public ProviderStats getOrCreateStats(User provider) {
        return providerStatsRepository.findByProviderId(provider.getId())
            .orElseGet(() -> {
                ProviderStats stats = new ProviderStats();
                stats.setProvider(provider);
                stats.setProviderId(provider.getId());
                return providerStatsRepository.save(stats);
            });
    }
    
    public void updateRatingStats(User provider) {
        ProviderStats stats = getOrCreateStats(provider);
        
        // Update rating statistics
        Optional<BigDecimal> avgRating = ratingRepository.findAverageRatingByUser(provider);
        stats.setAverageRating(avgRating.orElse(BigDecimal.ZERO));
        stats.setTotalRatings(ratingRepository.countRatingsByUser(provider).intValue());
        
        // Update detailed scores
        stats.setAverageQualityScore(
            ratingRepository.findAverageQualityScoreByUser(provider).orElse(BigDecimal.ZERO));
        stats.setAverageCommunicationScore(
            ratingRepository.findAverageCommunicationScoreByUser(provider).orElse(BigDecimal.ZERO));
        stats.setAverageTimelinessScore(
            ratingRepository.findAverageTimelinessScoreByUser(provider).orElse(BigDecimal.ZERO));
        stats.setAverageProfessionalismScore(
            ratingRepository.findAverageProfessionalismScoreByUser(provider).orElse(BigDecimal.ZERO));
        
        providerStatsRepository.save(stats);
    }
    
    public void updateProposalStats(User provider) {
        ProviderStats stats = getOrCreateStats(provider);
        
        // Count total proposals
        Long totalProposals = proposalRepository.countByProvider(provider);
        stats.setTotalProposals(totalProposals.intValue());
        
        // Count accepted proposals
        Long acceptedProposals = proposalRepository.countByProviderAndStatus(provider, ProposalStatus.ACCEPTED);
        stats.setAcceptedProposals(acceptedProposals.intValue());
        
        // For completed jobs, we need to check if the service request is closed
        // This is a simplified approach - you might want to add a more sophisticated completion tracking
        Long completedJobs = proposalRepository.countCompletedJobsByProvider(provider);
        stats.setCompletedJobs(completedJobs.intValue());
        
        providerStatsRepository.save(stats);
    }
    
    public void updateResponseTime(User provider, BigDecimal responseTimeHours) {
        ProviderStats stats = getOrCreateStats(provider);
        
        // Simple average calculation - in production, you might want a more sophisticated approach
        if (stats.getAverageResponseTime() == null) {
            stats.setAverageResponseTime(responseTimeHours);
        } else {
            BigDecimal currentAvg = stats.getAverageResponseTime();
            BigDecimal newAvg = currentAvg.add(responseTimeHours)
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            stats.setAverageResponseTime(newAvg);
        }
        
        providerStatsRepository.save(stats);
    }
    
    public List<ProviderStats> getTopRatedProviders() {
        return providerStatsRepository.findTopRatedProviders();
    }
    
    public List<ProviderStats> getProvidersByMinimumRating(BigDecimal minRating) {
        return providerStatsRepository.findByMinimumRating(minRating);
    }
    
    public List<ProviderStats> getReliableProviders(BigDecimal minCompletionRate) {
        return providerStatsRepository.findByMinimumCompletionRate(minCompletionRate);
    }
    
    public List<ProviderStats> getFastResponders(BigDecimal maxResponseHours) {
        return providerStatsRepository.findFastestResponders(maxResponseHours);
    }
    
    public void recalculateAllStats(User provider) {
        updateRatingStats(provider);
        updateProposalStats(provider);
    }
    
    public Optional<ProviderStats> getProviderStats(Long providerId) {
        return providerStatsRepository.findByProviderId(providerId);
    }
}