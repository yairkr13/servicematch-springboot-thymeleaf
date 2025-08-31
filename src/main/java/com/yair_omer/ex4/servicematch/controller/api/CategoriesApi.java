package com.yair_omer.ex4.servicematch.controller.api;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CategoriesApi {

    private final CategoryRepository repo;

    public CategoriesApi(CategoryRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/api/categories")
    public List<Category> all() {
        return repo.findAll();
    }
}
