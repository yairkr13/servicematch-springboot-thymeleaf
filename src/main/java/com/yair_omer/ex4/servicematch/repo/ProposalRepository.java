package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.Proposal;
import com.yair_omer.ex4.servicematch.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProposalRepository extends JpaRepository<Proposal, Long> {
    List<Proposal> findAllByProviderOrderByCreatedAtDesc(User provider);
    List<Proposal> findAllByServiceRequest_IdOrderByCreatedAtAsc(Long requestId);
}
