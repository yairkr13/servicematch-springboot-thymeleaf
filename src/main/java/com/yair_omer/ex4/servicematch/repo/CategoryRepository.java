package com.yair_omer.ex4.servicematch.repo;

import com.yair_omer.ex4.servicematch.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {}
