package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    // ל-Seeker
    @EntityGraph(attributePaths = {"category"})
    List<ServiceRequest> findBySeekerUsernameOrderByCreatedAtDesc(String username);

    // ל-Provider – דפדוף בכלל ה-OPEN
    @EntityGraph(attributePaths = {"category"})
    List<ServiceRequest> findAllByStatusOrderByCreatedAtDesc(RequestStatus status);

    // ל-Provider – דפדוף לפי קטגוריה
    @EntityGraph(attributePaths = {"category"})
    List<ServiceRequest> findAllByStatusAndCategory_IdOrderByCreatedAtDesc(RequestStatus status, Long categoryId);

    // ל-view בודד עם קטגוריה
    @EntityGraph(attributePaths = {"category"})
    Optional<ServiceRequest> findWithCategoryById(Long id);
}
