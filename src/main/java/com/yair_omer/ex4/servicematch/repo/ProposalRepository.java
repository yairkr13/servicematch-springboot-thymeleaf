package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.Proposal;
import com.yair_omer.ex4.servicematch.model.ProposalStatus;
import com.yair_omer.ex4.servicematch.model.RequestStatus;
import com.yair_omer.ex4.servicematch.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProposalRepository extends JpaRepository<Proposal, Long> {
    List<Proposal> findAllByProviderOrderByCreatedAtDesc(User provider);
    List<Proposal> findAllByServiceRequest_IdOrderByCreatedAtAsc(Long requestId);
    
    // New methods for stats calculation
    Long countByProvider(User provider);
    
    Long countByProviderAndStatus(User provider, ProposalStatus status);
    
    @Query("SELECT COUNT(p) FROM Proposal p WHERE p.provider = :provider AND p.status = 'ACCEPTED' AND p.serviceRequest.status = 'CLOSED'")
    Long countCompletedJobsByProvider(@Param("provider") User provider);
    
    @Query("SELECT p FROM Proposal p WHERE p.provider = :provider AND p.status = :status ORDER BY p.createdAt DESC")
    List<Proposal> findByProviderAndStatus(@Param("provider") User provider, @Param("status") ProposalStatus status);
}
