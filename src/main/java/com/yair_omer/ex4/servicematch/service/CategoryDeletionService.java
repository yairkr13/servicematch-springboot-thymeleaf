package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.UserProfile;
import com.yair_omer.ex4.servicematch.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryDeletionService {

    private final CategoryRepository categoryRepository;
    private final ServiceRequestRepository serviceRequestRepository;
    private final UserProfileRepository userProfileRepository;
    private final ProposalRepository proposalRepository;
    private final ApplicationRepository applicationRepository;
    private final RatingRepository ratingRepository;

    public CategoryDeletionService(CategoryRepository categoryRepository,
                                 ServiceRequestRepository serviceRequestRepository,
                                 UserProfileRepository userProfileRepository,
                                 ProposalRepository proposalRepository,
                                 ApplicationRepository applicationRepository,
                                 RatingRepository ratingRepository) {
        this.categoryRepository = categoryRepository;
        this.serviceRequestRepository = serviceRequestRepository;
        this.userProfileRepository = userProfileRepository;
        this.proposalRepository = proposalRepository;
        this.applicationRepository = applicationRepository;
        this.ratingRepository = ratingRepository;
    }

    public CategoryUsageInfo getCategoryUsageInfo(Long categoryId) {
        try {
            Category category = categoryRepository.findById(categoryId).orElse(null);
            if (category == null) {
                return null;
            }

            // For now, return basic info without complex queries to avoid lazy loading issues
            return new CategoryUsageInfo(category, java.util.Collections.emptyList(), java.util.Collections.emptyList());
        } catch (Exception e) {
            System.err.println("Error getting category usage info: " + e.getMessage());
            return null;
        }
    }

    @Transactional
    public void deleteCategoryAndAllRelatedData(Long categoryId) {
        try {
            Category category = categoryRepository.findById(categoryId).orElse(null);
            if (category == null) {
                throw new RuntimeException("Category not found");
            }

            // Find all service requests that use this category
            List<ServiceRequest> requestsToDelete = serviceRequestRepository.findAll().stream()
                    .filter(request -> request.getCategory() != null && request.getCategory().getId().equals(categoryId))
                    .toList();

            // Delete each service request and all its related data
            for (ServiceRequest request : requestsToDelete) {
                // Delete all ratings for proposals of this request
                List<Long> proposalIds = proposalRepository.findAllByServiceRequest_IdOrderByCreatedAtAsc(request.getId())
                        .stream().map(proposal -> proposal.getId()).toList();
                
                for (Long proposalId : proposalIds) {
                    ratingRepository.findAll().stream()
                            .filter(rating -> rating.getProposal() != null && rating.getProposal().getId().equals(proposalId))
                            .forEach(ratingRepository::delete);
                }

                // Delete all applications for this request
                applicationRepository.findByServiceRequestId(request.getId())
                        .forEach(applicationRepository::delete);

                // Delete all proposals for this request
                proposalRepository.findAllByServiceRequest_IdOrderByCreatedAtAsc(request.getId())
                        .forEach(proposalRepository::delete);

                // Delete the service request itself
                serviceRequestRepository.delete(request);
            }

            // Remove category from user profiles (but don't delete the profiles)
            userProfileRepository.findAll().forEach(profile -> {
                if (profile.getSpecializedCategories() != null) {
                    boolean removed = profile.getSpecializedCategories().removeIf(cat -> cat.getId().equals(categoryId));
                    if (removed) {
                        userProfileRepository.save(profile);
                    }
                }
            });

            // Finally, delete the category
            categoryRepository.delete(category);
            
        } catch (Exception e) {
            System.err.println("Error in category deletion: " + e.getMessage());
            throw new RuntimeException("Failed to delete category: " + e.getMessage());
        }
    }

    public static class CategoryUsageInfo {
        private final Category category;
        private final List<ServiceRequest> affectedRequests;
        private final List<UserProfile> affectedProfiles;

        public CategoryUsageInfo(Category category, List<ServiceRequest> affectedRequests, List<UserProfile> affectedProfiles) {
            this.category = category;
            this.affectedRequests = affectedRequests;
            this.affectedProfiles = affectedProfiles;
        }

        public Category getCategory() { return category; }
        public List<ServiceRequest> getAffectedRequests() { return affectedRequests; }
        public List<UserProfile> getAffectedProfiles() { return affectedProfiles; }
        
        public boolean isInUse() {
            return !affectedRequests.isEmpty() || !affectedProfiles.isEmpty();
        }
        
        public int getTotalAffectedItems() {
            return affectedRequests.size() + affectedProfiles.size();
        }
    }
}