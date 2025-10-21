package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    
    Optional<UserProfile> findByUserId(Long userId);
    
    @Query("SELECT up FROM UserProfile up LEFT JOIN FETCH up.specializedCategories WHERE up.userId = :userId")
    Optional<UserProfile> findByUserIdWithCategories(@Param("userId") Long userId);
    
    @Query("SELECT up FROM UserProfile up WHERE up.location LIKE %:location%")
    List<UserProfile> findByLocationContaining(@Param("location") String location);
    
    @Query("SELECT up FROM UserProfile up WHERE up.skills LIKE %:skill%")
    List<UserProfile> findBySkillsContaining(@Param("skill") String skill);
    
    @Query("SELECT up FROM UserProfile up JOIN up.specializedCategories c WHERE c = :category")
    List<UserProfile> findBySpecializedCategory(@Param("category") Category category);
    
    @Query("SELECT up FROM UserProfile up WHERE up.yearsOfExperience >= :minYears")
    List<UserProfile> findByMinimumExperience(@Param("minYears") Integer minYears);
    
    @Query("SELECT up FROM UserProfile up WHERE up.user.role = 'PROVIDER' AND up.location LIKE %:location%")
    List<UserProfile> findProvidersByLocation(@Param("location") String location);
}