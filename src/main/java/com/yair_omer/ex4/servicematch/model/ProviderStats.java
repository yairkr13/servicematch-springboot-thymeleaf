package com.yair_omer.ex4.servicematch.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "provider_stats")
public class ProviderStats {
    
    @Id
    private Long providerId;
    
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "provider_id")
    private User provider;
    
    // Rating statistics
    @Column(precision = 3, scale = 2)
    private BigDecimal averageRating;
    
    @Column(nullable = false)
    private Integer totalRatings = 0;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal averageQualityScore;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal averageCommunicationScore;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal averageTimelinessScore;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal averageProfessionalismScore;
    
    // Performance statistics
    @Column(nullable = false)
    private Integer totalProposals = 0;
    
    @Column(nullable = false)
    private Integer acceptedProposals = 0;
    
    @Column(nullable = false)
    private Integer completedJobs = 0;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal acceptanceRate; // Percentage
    
    @Column(precision = 5, scale = 2)
    private BigDecimal completionRate; // Percentage
    
    // Response time in hours
    @Column(precision = 8, scale = 2)
    private BigDecimal averageResponseTime;
    
    @Column(nullable = false)
    private LocalDateTime lastUpdated;
    
    @PrePersist
    @PreUpdate
    void onUpdate() {
        lastUpdated = LocalDateTime.now();
        
        // Calculate rates
        if (totalProposals > 0) {
            acceptanceRate = BigDecimal.valueOf(acceptedProposals)
                .divide(BigDecimal.valueOf(totalProposals), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        }
        
        if (acceptedProposals > 0) {
            completionRate = BigDecimal.valueOf(completedJobs)
                .divide(BigDecimal.valueOf(acceptedProposals), 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        }
    }
    
    // Getters and setters
    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }
    
    public User getProvider() { return provider; }
    public void setProvider(User provider) { this.provider = provider; }
    
    public BigDecimal getAverageRating() { return averageRating; }
    public void setAverageRating(BigDecimal averageRating) { this.averageRating = averageRating; }
    
    public Integer getTotalRatings() { return totalRatings; }
    public void setTotalRatings(Integer totalRatings) { this.totalRatings = totalRatings; }
    
    public BigDecimal getAverageQualityScore() { return averageQualityScore; }
    public void setAverageQualityScore(BigDecimal averageQualityScore) { this.averageQualityScore = averageQualityScore; }
    
    public BigDecimal getAverageCommunicationScore() { return averageCommunicationScore; }
    public void setAverageCommunicationScore(BigDecimal averageCommunicationScore) { this.averageCommunicationScore = averageCommunicationScore; }
    
    public BigDecimal getAverageTimelinessScore() { return averageTimelinessScore; }
    public void setAverageTimelinessScore(BigDecimal averageTimelinessScore) { this.averageTimelinessScore = averageTimelinessScore; }
    
    public BigDecimal getAverageProfessionalismScore() { return averageProfessionalismScore; }
    public void setAverageProfessionalismScore(BigDecimal averageProfessionalismScore) { this.averageProfessionalismScore = averageProfessionalismScore; }
    
    public Integer getTotalProposals() { return totalProposals; }
    public void setTotalProposals(Integer totalProposals) { this.totalProposals = totalProposals; }
    
    public Integer getAcceptedProposals() { return acceptedProposals; }
    public void setAcceptedProposals(Integer acceptedProposals) { this.acceptedProposals = acceptedProposals; }
    
    public Integer getCompletedJobs() { return completedJobs; }
    public void setCompletedJobs(Integer completedJobs) { this.completedJobs = completedJobs; }
    
    public BigDecimal getAcceptanceRate() { return acceptanceRate; }
    public BigDecimal getCompletionRate() { return completionRate; }
    
    public BigDecimal getAverageResponseTime() { return averageResponseTime; }
    public void setAverageResponseTime(BigDecimal averageResponseTime) { this.averageResponseTime = averageResponseTime; }
    
    public LocalDateTime getLastUpdated() { return lastUpdated; }
}