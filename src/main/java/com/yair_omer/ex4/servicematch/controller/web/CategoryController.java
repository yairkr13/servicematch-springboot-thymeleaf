package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/categories")
@PreAuthorize("hasRole('PROVIDER')")
public class CategoryController {

    private final CategoryRepository categories;

    public CategoryController(CategoryRepository categories) {
        this.categories = categories;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", categories.findAll());
        return "categories/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult binding) {
        if (binding.hasErrors()) return "categories/form";

        // מניעת כפילויות (Insensitive)
        if (categories.findByNameIgnoreCase(category.getName().trim()).isPresent()) {
            binding.rejectValue("name", "dup", "Category already exists");
            return "categories/form";
        }

        category.setName(category.getName().trim());
        categories.save(category);
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Category c = categories.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        model.addAttribute("category", c);
        return "categories/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") Category category,
                         BindingResult binding) {
        if (binding.hasErrors()) return "categories/form";

        category.setId(id);
        category.setName(category.getName().trim());
        categories.save(category);
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        categories.deleteById(id);
        return "redirect:/categories";
    }
}
