package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.Application;
import com.yair_omer.ex4.servicematch.model.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    
    // Find applications for a specific request
    @Query("select a from Application a " +
           "join fetch a.provider " +
           "where a.serviceRequest.id = :requestId " +
           "order by a.appliedAt desc")
    List<Application> findByServiceRequestId(Long requestId);
    
    // Find applications by provider
    @Query("select a from Application a " +
           "join fetch a.serviceRequest sr " +
           "left join fetch sr.category " +
           "where a.provider.email = :providerEmail " +
           "order by a.appliedAt desc")
    List<Application> findByProviderEmail(String providerEmail);
    
    // Check if provider already applied to a request
    @Query("select a from Application a " +
           "where a.serviceRequest.id = :requestId " +
           "and a.provider.email = :providerEmail")
    Optional<Application> findByServiceRequestIdAndProviderEmail(Long requestId, String providerEmail);
    
    // Find applications for requests owned by a seeker
    @Query("select a from Application a " +
           "join fetch a.provider " +
           "join fetch a.serviceRequest sr " +
           "join fetch sr.seeker " +
           "left join fetch sr.category " +
           "where sr.seeker.email = :seekerEmail " +
           "and a.status = :status " +
           "order by a.appliedAt desc")
    List<Application> findBySeekerEmailAndStatus(String seekerEmail, ApplicationStatus status);
    
    // Count pending applications for a seeker
    @Query("select count(a) from Application a " +
           "join a.serviceRequest sr " +
           "where sr.seeker.email = :seekerEmail " +
           "and a.status = 'PENDING'")
    long countPendingApplicationsForSeeker(String seekerEmail);
}