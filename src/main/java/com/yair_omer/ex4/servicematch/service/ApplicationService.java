package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.model.*;
import com.yair_omer.ex4.servicematch.repo.ApplicationRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationService {
    
    private final ApplicationRepository applicationRepo;
    private final ServiceRequestRepository requestRepo;
    private final UserRepository userRepo;
    
    public ApplicationService(ApplicationRepository applicationRepo,
                            ServiceRequestRepository requestRepo,
                            UserRepository userRepo) {
        this.applicationRepo = applicationRepo;
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
    }
    
    /**
     * Provider applies to a service request
     */
    @Transactional
    public Application applyToRequest(Long requestId, String providerEmail, String message) {
        // Check if provider already applied
        if (applicationRepo.findByServiceRequestIdAndProviderEmail(requestId, providerEmail).isPresent()) {
            throw new IllegalStateException("You have already applied to this request");
        }
        
        ServiceRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        
        if (request.getStatus() != RequestStatus.OPEN) {
            throw new IllegalStateException("Can only apply to open requests");
        }
        
        User provider = userRepo.findByEmailIgnoreCase(providerEmail)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found"));
        
        if (!provider.getRole().equals("PROVIDER")) {
            throw new IllegalStateException("Only providers can apply to requests");
        }
        
        Application application = new Application(request, provider, message);
        return applicationRepo.save(application);
    }
    
    /**
     * Get applications for a specific request (for seeker to review)
     */
    @Transactional(readOnly = true)
    public List<Application> getApplicationsForRequest(Long requestId, String seekerEmail) {
        ServiceRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        
        if (!request.getSeeker().getEmail().equalsIgnoreCase(seekerEmail)) {
            throw new IllegalStateException("You can only view applications for your own requests");
        }
        
        return applicationRepo.findByServiceRequestId(requestId);
    }
    
    /**
     * Seeker approves a provider application
     */
    @Transactional
    public void approveApplication(Long applicationId, String seekerEmail) {
        Application application = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        
        ServiceRequest request = application.getServiceRequest();
        if (!request.getSeeker().getEmail().equalsIgnoreCase(seekerEmail)) {
            throw new IllegalStateException("You can only approve applications for your own requests");
        }
        
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Can only approve pending applications");
        }
        
        // Approve this application
        application.setStatus(ApplicationStatus.APPROVED);
        
        // Reject all other applications for this request
        List<Application> otherApplications = applicationRepo.findByServiceRequestId(request.getId());
        for (Application other : otherApplications) {
            if (!other.getId().equals(applicationId) && other.getStatus() == ApplicationStatus.PENDING) {
                other.setStatus(ApplicationStatus.REJECTED);
            }
        }
        
        // Update request status to IN_PROGRESS
        request.setStatus(RequestStatus.IN_PROGRESS);
    }
    
    /**
     * Seeker rejects a provider application
     */
    @Transactional
    public void rejectApplication(Long applicationId, String seekerEmail) {
        Application application = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        
        ServiceRequest request = application.getServiceRequest();
        if (!request.getSeeker().getEmail().equalsIgnoreCase(seekerEmail)) {
            throw new IllegalStateException("You can only reject applications for your own requests");
        }
        
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Can only reject pending applications");
        }
        
        application.setStatus(ApplicationStatus.REJECTED);
    }
    
    /**
     * Get provider's applications
     */
    @Transactional(readOnly = true)
    public List<Application> getProviderApplications(String providerEmail) {
        return applicationRepo.findByProviderEmail(providerEmail);
    }
    
    /**
     * Check if provider has already applied to a request
     */
    @Transactional(readOnly = true)
    public boolean hasProviderApplied(Long requestId, String providerEmail) {
        return applicationRepo.findByServiceRequestIdAndProviderEmail(requestId, providerEmail).isPresent();
    }
    
    /**
     * Get pending applications count for seeker
     */
    @Transactional(readOnly = true)
    public long getPendingApplicationsCount(String seekerEmail) {
        return applicationRepo.countPendingApplicationsForSeeker(seekerEmail);
    }
}