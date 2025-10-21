package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.Rating;
import com.yair_omer.ex4.servicematch.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Long> {
    
    List<Rating> findByRatedUserOrderByCreatedAtDesc(User ratedUser);
    
    List<Rating> findByRaterOrderByCreatedAtDesc(User rater);
    
    Optional<Rating> findByProposalIdAndRaterId(Long proposalId, Long raterId);
    
    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.ratedUser = :user")
    Optional<BigDecimal> findAverageRatingByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(r) FROM Rating r WHERE r.ratedUser = :user")
    Long countRatingsByUser(@Param("user") User user);
    
    @Query("SELECT AVG(r.qualityScore) FROM Rating r WHERE r.ratedUser = :user AND r.qualityScore IS NOT NULL")
    Optional<BigDecimal> findAverageQualityScoreByUser(@Param("user") User user);
    
    @Query("SELECT AVG(r.communicationScore) FROM Rating r WHERE r.ratedUser = :user AND r.communicationScore IS NOT NULL")
    Optional<BigDecimal> findAverageCommunicationScoreByUser(@Param("user") User user);
    
    @Query("SELECT AVG(r.timelinessScore) FROM Rating r WHERE r.ratedUser = :user AND r.timelinessScore IS NOT NULL")
    Optional<BigDecimal> findAverageTimelinessScoreByUser(@Param("user") User user);
    
    @Query("SELECT AVG(r.professionalismScore) FROM Rating r WHERE r.ratedUser = :user AND r.professionalismScore IS NOT NULL")
    Optional<BigDecimal> findAverageProfessionalismScoreByUser(@Param("user") User user);
    
    @Query("SELECT r FROM Rating r WHERE r.ratedUser = :user AND r.score >= :minScore ORDER BY r.createdAt DESC")
    List<Rating> findHighRatingsByUser(@Param("user") User user, @Param("minScore") Integer minScore);
}