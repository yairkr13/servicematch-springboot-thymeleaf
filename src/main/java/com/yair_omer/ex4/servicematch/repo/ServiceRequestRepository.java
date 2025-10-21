package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    // "הבקשות שלי" - אם התבנית מציגה קטגוריה, ממליץ גם כאן לעשות fetch join
    @Query("select r from ServiceRequest r " +
            "left join fetch r.category " +
            "join fetch r.seeker " +
            "where lower(r.seeker.email) = lower(:email) " +
            "order by r.createdAt desc")
    List<ServiceRequest> findBySeekerEmailOrderByCreatedAtDesc(String email);

    // BROWSE: סטטוס בלבד + fetch join לקטגוריה ו-seeker
    @Query("select r from ServiceRequest r " +
            "left join fetch r.category " +
            "join fetch r.seeker " +
            "where r.status = :status " +
            "order by r.createdAt desc")
    List<ServiceRequest> findAllByStatusOrderByCreatedAtDesc(RequestStatus status);

    // BROWSE: סטטוס + קטגוריה מסוימת + fetch join
    @Query("select r from ServiceRequest r " +
            "join fetch r.category c " +
            "join fetch r.seeker " +
            "where r.status = :status and c.id = :categoryId " +
            "order by r.createdAt desc")
    List<ServiceRequest> findAllByStatusAndCategory_IdOrderByCreatedAtDesc(RequestStatus status, Long categoryId);

    // טופס עריכה שזקוק לקטגוריה ו-seeker
    @Query("select r from ServiceRequest r " +
            "left join fetch r.category " +
            "join fetch r.seeker " +
            "where r.id = :id")
    Optional<ServiceRequest> findWithCategoryById(Long id);
    
    // Search methods for session-based search
    @Query("select r from ServiceRequest r " +
            "left join fetch r.category " +
            "join fetch r.seeker " +
            "where (lower(r.title) like lower(concat('%', :title, '%')) " +
            "or lower(r.description) like lower(concat('%', :description, '%'))) " +
            "order by r.createdAt desc")
    List<ServiceRequest> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String title, String description);
    
    // Count active requests for request limit checking
    @Query("select count(r) from ServiceRequest r " +
            "where lower(r.seeker.email) = lower(:email) " +
            "and r.status in (:activeStatuses)")
    long countActiveRequestsByEmail(String email, List<RequestStatus> activeStatuses);
}
