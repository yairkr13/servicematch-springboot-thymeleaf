package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.ProviderRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProviderRatingRepository extends JpaRepository<ProviderRating, Long> {
    
    // Find all ratings for a specific provider
    @Query("select r from ProviderRating r " +
           "join fetch r.seeker " +
           "join fetch r.application a " +
           "join fetch a.serviceRequest sr " +
           "where r.provider.id = :providerId " +
           "order by r.createdAt desc")
    List<ProviderRating> findByProviderId(Long providerId);
    
    // Calculate average rating for a provider
    @Query("select avg(r.rating) from ProviderRating r where r.provider.id = :providerId")
    Double getAverageRatingForProvider(Long providerId);
    
    // Count total ratings for a provider
    @Query("select count(r) from ProviderRating r where r.provider.id = :providerId")
    Long countRatingsForProvider(Long providerId);
    
    // Check if seeker has already rated this application
    @Query("select r from ProviderRating r " +
           "where r.application.id = :applicationId " +
           "and r.seeker.email = :seekerEmail")
    Optional<ProviderRating> findByApplicationIdAndSeekerEmail(Long applicationId, String seekerEmail);
    
    // Find ratings that can be given (completed applications without ratings)
    @Query("select a from Application a " +
           "join fetch a.provider " +
           "join fetch a.serviceRequest sr " +
           "join fetch sr.seeker " +
           "left join fetch sr.category " +
           "where sr.seeker.email = :seekerEmail " +
           "and a.status = com.yair_omer.ex4.servicematch.model.ApplicationStatus.APPROVED " +
           "and sr.status = com.yair_omer.ex4.servicematch.model.RequestStatus.CLOSED " +
           "and not exists (select r from ProviderRating r where r.application = a)")
    List<com.yair_omer.ex4.servicematch.model.Application> findRateableApplicationsForSeeker(String seekerEmail);
    
    // Find all ratings where user is the seeker
    @Query("select r from ProviderRating r where r.seeker.id = :seekerId")
    List<ProviderRating> findBySeekerIdOrderByCreatedAtDesc(Long seekerId);
    
    // Find all ratings where user is the provider  
    @Query("select r from ProviderRating r where r.provider.id = :providerId")
    List<ProviderRating> findByProviderIdOrderByCreatedAtDesc(Long providerId);
}