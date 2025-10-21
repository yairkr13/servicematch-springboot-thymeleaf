package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.ProviderStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProviderStatsRepository extends JpaRepository<ProviderStats, Long> {
    
    Optional<ProviderStats> findByProviderId(Long providerId);
    
    @Query("SELECT ps FROM ProviderStats ps WHERE ps.averageRating >= :minRating ORDER BY ps.averageRating DESC")
    List<ProviderStats> findByMinimumRating(@Param("minRating") BigDecimal minRating);
    
    @Query("SELECT ps FROM ProviderStats ps WHERE ps.totalRatings >= :minRatings ORDER BY ps.averageRating DESC")
    List<ProviderStats> findByMinimumRatingCount(@Param("minRatings") Integer minRatings);
    
    @Query("SELECT ps FROM ProviderStats ps WHERE ps.completionRate >= :minRate ORDER BY ps.completionRate DESC")
    List<ProviderStats> findByMinimumCompletionRate(@Param("minRate") BigDecimal minRate);
    
    @Query("SELECT ps FROM ProviderStats ps ORDER BY ps.averageRating DESC, ps.totalRatings DESC")
    List<ProviderStats> findTopRatedProviders();
    
    @Query("SELECT ps FROM ProviderStats ps WHERE ps.averageResponseTime <= :maxHours ORDER BY ps.averageResponseTime ASC")
    List<ProviderStats> findFastestResponders(@Param("maxHours") BigDecimal maxHours);
}