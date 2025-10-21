package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDeletionService {

    private final UserRepository userRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final ProposalRepository proposalRepository;
    private final ApplicationRepository applicationRepository;
    private final RatingRepository ratingRepository;
    private final ProviderRatingRepository providerRatingRepository;
    private final ProviderStatsRepository providerStatsRepository;

    public UserDeletionService(UserRepository userRepository,
                              ServiceRequestRepository serviceRequestRepository,
                              ProposalRepository proposalRepository,
                              ApplicationRepository applicationRepository,
                              RatingRepository ratingRepository,
                              ProviderRatingRepository providerRatingRepository,
                              ProviderStatsRepository providerStatsRepository) {
        this.userRepository = userRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.proposalRepository = proposalRepository;
        this.applicationRepository = applicationRepository;
        this.ratingRepository = ratingRepository;
        this.providerRatingRepository = providerRatingRepository;
        this.providerStatsRepository = providerStatsRepository;
    }

    @Transactional
    public void deleteUserAndAllRelatedData(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        deleteUserAndAllRelatedData(user);
    }

    @Transactional
    public void deleteUserAndAllRelatedData(User user) {
        // 1. Delete provider stats if this user is a provider
        providerStatsRepository.findById(user.getId()).ifPresent(providerStatsRepository::delete);
        
        // 2. Delete all provider ratings where this user is the seeker or provider
        providerRatingRepository.deleteAll(providerRatingRepository.findBySeekerIdOrderByCreatedAtDesc(user.getId()));
        providerRatingRepository.deleteAll(providerRatingRepository.findByProviderIdOrderByCreatedAtDesc(user.getId()));
        
        // 3. Delete all ratings where this user is the rater or the rated user
        ratingRepository.deleteAll(ratingRepository.findByRaterOrderByCreatedAtDesc(user));
        ratingRepository.deleteAll(ratingRepository.findByRatedUserOrderByCreatedAtDesc(user));
        
        // 4. Delete all applications where this user is the provider
        applicationRepository.deleteAll(applicationRepository.findByProviderEmail(user.getEmail()));
        
        // 5. Delete all proposals where this user is the provider
        proposalRepository.deleteAll(proposalRepository.findAllByProviderOrderByCreatedAtDesc(user));
        
        // 6. Delete all service requests where this user is the seeker
        // This will also cascade delete related proposals and applications due to the relationships
        serviceRequestRepository.deleteAll(serviceRequestRepository.findBySeekerEmailOrderByCreatedAtDesc(user.getEmail()));
        
        // 7. Finally, delete the user
        userRepository.delete(user);
    }
}