package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.dto.ServiceRequestDTO;
import com.yair_omer.ex4.servicematch.exception.RequestLimitExceededException;
import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class ServiceRequestService {

    private final ServiceRequestRepository requestRepo;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepo;

    public ServiceRequestService(ServiceRequestRepository requestRepo,
                                 CategoryRepository categoryRepo,
                                 UserRepository userRepo) {
        this.requestRepo = requestRepo;
        this.categoryRepo = categoryRepo;
        this.userRepo = userRepo;
    }

    /* רשימת הבקשות של המשתמש המחובר לפי האימייל (principal) */
    @Transactional(readOnly = true)
    public List<ServiceRequest> findMy(String email) {
        return requestRepo.findBySeekerEmailOrderByCreatedAtDesc(email);
    }

    /* טעינת בקשה בודדת ששייכת למשתמש (עם קטגוריה ל-Thymeleaf) */
    @Transactional(readOnly = true)
    public ServiceRequest findByIdForOwner(Long id, String email) {
        ServiceRequest req = requestRepo.findWithCategoryById(id)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (!req.getSeeker().getEmail().equalsIgnoreCase(email)) {
            throw new IllegalStateException("Forbidden");
        }
        return req;
    }

    /* יצירת בקשה חדשה */
    @Transactional
    public ServiceRequest create(String email, ServiceRequestDTO dto) {
        User seeker = userRepo.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Check request limit for non-Pro users
        if (!Boolean.TRUE.equals(seeker.getIsPro())) {
            long activeRequestCount = countActiveRequests(email);
            if (activeRequestCount >= 2) {
                throw new RequestLimitExceededException("Non-Pro users can have a maximum of 2 active requests. Upgrade to PRO for unlimited requests.");
            }
        }

        Category category = categoryRepo.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        ServiceRequest req = new ServiceRequest();
        req.setTitle(dto.getTitle());
        req.setDescription(dto.getDescription());
        req.setCategory(category);
        req.setDesiredDate(dto.getDesiredDate());
        req.setStatus(RequestStatus.OPEN);
        req.setSeeker(seeker);

        return requestRepo.save(req);
    }

    /* עדכון בקשה - מותר כשהיא OPEN או IN_PROGRESS */
    @Transactional
    public ServiceRequest update(Long id, String email, ServiceRequestDTO dto) {
        ServiceRequest req = findByIdForOwner(id, email);

        if (req.getStatus() != RequestStatus.OPEN && req.getStatus() != RequestStatus.IN_PROGRESS) {
            throw new IllegalStateException("You can edit only OPEN or IN_PROGRESS requests");
        }

        Category category = categoryRepo.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        req.setTitle(dto.getTitle());
        req.setDescription(dto.getDescription());
        req.setCategory(category);
        req.setDesiredDate(dto.getDesiredDate());

        return req; // מנוהל ע"י Persistence Context
    }

    @Transactional public void inProgress(Long id, String email) {
        ServiceRequest req = findByIdForOwner(id, email);
        if (req.getStatus() != RequestStatus.OPEN) {
            throw new IllegalStateException("Only OPEN requests can be marked as IN_PROGRESS");
        }
        req.setStatus(RequestStatus.IN_PROGRESS);
    }

    @Transactional public void close(Long id, String email) {
        ServiceRequest req = findByIdForOwner(id, email);
        req.setStatus(RequestStatus.CLOSED);
    }

    @Transactional public void cancel(Long id, String email) {
        ServiceRequest req = findByIdForOwner(id, email);
        req.setStatus(RequestStatus.CANCELLED);
    }

    @Transactional public void reopen(Long id, String email) {
        ServiceRequest req = findByIdForOwner(id, email);
        if (req.getStatus() != RequestStatus.CLOSED && req.getStatus() != RequestStatus.CANCELLED) {
            throw new IllegalStateException("Only CLOSED or CANCELLED requests can be reopened");
        }
        req.setStatus(RequestStatus.OPEN);
    }

    @Transactional public void delete(Long id, String email) {
        ServiceRequest req = findByIdForOwner(id, email);
        
        // Only allow deletion of OPEN or CANCELLED requests to prevent data integrity issues
        if (req.getStatus() != RequestStatus.OPEN && req.getStatus() != RequestStatus.CANCELLED) {
            throw new IllegalStateException("Only OPEN or CANCELLED requests can be deleted");
        }
        
        requestRepo.delete(req);
    }

    /* Count active requests for a user (OPEN and IN_PROGRESS count toward limit) */
    @Transactional(readOnly = true)
    public long countActiveRequests(String email) {
        List<RequestStatus> activeStatuses = Arrays.asList(RequestStatus.OPEN, RequestStatus.IN_PROGRESS);
        return requestRepo.countActiveRequestsByEmail(email, activeStatuses);
    }

    /* Check if user can create new request (for UI logic) */
    @Transactional(readOnly = true)
    public boolean canCreateNewRequest(String email) {
        User user = userRepo.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) {
            return false;
        }
        
        // Pro users can always create requests
        if (Boolean.TRUE.equals(user.getIsPro())) {
            return true;
        }
        
        // Non-Pro users are limited to 2 active requests
        return countActiveRequests(email) < 2;
    }
}
