package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class CategoriesPageController {

    private final CategoryRepository repo;

    public CategoriesPageController(CategoryRepository repo) {
        this.repo = repo;
    }

    // LIST
    @GetMapping("/categories")
    public String list(Model model) {
        model.addAttribute("items", repo.findAll());
        return "categories/list";
    }

    // NEW (form)
    @GetMapping("/categories/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/form";
    }

    // CREATE (submit)
    @PostMapping("/categories")
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult br) {
        if (br.hasErrors()) return "categories/form";
        try {
            repo.save(category);
            return "redirect:/categories";
        } catch (DataIntegrityViolationException ex) {
            br.rejectValue("name", "dup", "Category name already exists");
            return "categories/form";
        }
    }

    // EDIT (form)
    @GetMapping("/categories/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Category category = repo.findById(id).orElseThrow();
        model.addAttribute("category", category);
        return "categories/form"; // משתמשים באותה תבנית
    }

    // UPDATE (submit)
    @PostMapping("/categories/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") Category form,
                         BindingResult br) {
        if (br.hasErrors()) return "categories/form";
        try {
            Category existing = repo.findById(id).orElseThrow();
            existing.setName(form.getName());
            repo.save(existing);
            return "redirect:/categories";
        } catch (DataIntegrityViolationException ex) {
            br.rejectValue("name", "dup", "Category name already exists");
            return "categories/form";
        }
    }

    // DELETE
    @PostMapping("/categories/{id}/delete")
    public String delete(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/categories";
    }
}
