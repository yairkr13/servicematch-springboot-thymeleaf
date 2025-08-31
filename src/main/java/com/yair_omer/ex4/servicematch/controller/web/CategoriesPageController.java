package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CategoriesPageController {
    private final CategoryRepository repo;
    public CategoriesPageController(CategoryRepository repo) { this.repo = repo; }

    @GetMapping("/categories")
    public String list(Model model) {
        model.addAttribute("items", repo.findAll());
        return "categories/list";
    }
}
