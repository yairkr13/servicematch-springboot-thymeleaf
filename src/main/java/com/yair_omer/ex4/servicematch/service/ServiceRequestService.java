package com.yair_omer.ex4.servicematch.service;

import com.yair_omer.ex4.servicematch.dto.ServiceRequestDTO;
import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.repo.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional(readOnly = true)
    public List<ServiceRequest> findMy(String username) {
        return requestRepo.findBySeekerUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional(readOnly = true)
    public ServiceRequest findByIdForOwner(Long id, String username) {
        ServiceRequest req = requestRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (!req.getSeeker().getUsername().equals(username)) {
            throw new IllegalStateException("Forbidden");
        }
        return req;
    }

    @Transactional
    public ServiceRequest create(String username, ServiceRequestDTO dto) {
        User seeker = userRepo.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Category category = categoryRepo.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        ServiceRequest req = new ServiceRequest();
        req.setTitle(dto.getTitle());
        req.setDescription(dto.getDescription());
        req.setCategory(category);
        req.setDesiredDate(dto.getDesiredDate()); // עכשיו קיים ב-Entity
        req.setStatus(RequestStatus.OPEN);
        req.setSeeker(seeker);

        return requestRepo.save(req);
    }

    @Transactional
    public ServiceRequest update(Long id, String username, ServiceRequestDTO dto) {
        ServiceRequest req = findByIdForOwner(id, username);

        if (req.getStatus() != RequestStatus.OPEN) {
            throw new IllegalStateException("Only OPEN requests can be edited");
        }

        Category category = categoryRepo.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        req.setTitle(dto.getTitle());
        req.setDescription(dto.getDescription());
        req.setCategory(category);
        req.setDesiredDate(dto.getDesiredDate());

        return req; // מנוהל ע"י Persistence Context
    }

    @Transactional
    public void close(Long id, String username) {
        ServiceRequest req = findByIdForOwner(id, username);
        req.setStatus(RequestStatus.CLOSED);
    }

    @Transactional
    public void cancel(Long id, String username) {
        ServiceRequest req = findByIdForOwner(id, username);
        req.setStatus(RequestStatus.CANCELLED);
    }
}
