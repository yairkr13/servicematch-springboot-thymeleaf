package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findByRole(String role);
    List<User> findByBanned(Boolean banned);
    Optional<User> findByEmailIgnoreCaseAndBanned(String email, Boolean banned);
}
