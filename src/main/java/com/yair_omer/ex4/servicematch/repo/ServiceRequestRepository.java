package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    List<ServiceRequest> findAllBySeekerOrderByCreatedAtDesc(User seeker);
    List<ServiceRequest> findBySeekerUsernameOrderByCreatedAtDesc(String username);
    List<ServiceRequest> findAllByStatusOrderByCreatedAtDesc(RequestStatus status);
    List<ServiceRequest> findAllByStatusAndCategory_IdOrderByCreatedAtDesc(RequestStatus status, Long categoryId);
}
