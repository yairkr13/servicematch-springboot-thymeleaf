package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.service.CategoryDeletionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/categories")
@PreAuthorize("hasRole('PROVIDER') or hasRole('ADMIN')")
public class CategoryController {

    private final CategoryRepository categories;
    private final CategoryDeletionService categoryDeletionService;

    public CategoryController(CategoryRepository categories, CategoryDeletionService categoryDeletionService) {
        this.categories = categories;
        this.categoryDeletionService = categoryDeletionService;
    }

    @GetMapping
    public String list(Model model) {
        try {
            var allCategories = categories.findAll();
            model.addAttribute("items", allCategories);
            
            // For now, let's skip the complex usage calculation to get the page working
            // We'll add a simpler version later
            model.addAttribute("usageInfoMap", new java.util.HashMap<>());
            
            return "categories/categoriesList";
        } catch (Exception e) {
            System.err.println("Error in categories list: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Error loading categories: " + e.getMessage());
            return "error/500";
        }
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        return "categories/categoriesForm";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("category") Category category,
                         BindingResult binding) {
        if (binding.hasErrors()) return "categories/categoriesForm";

        // מניעת כפילויות (Insensitive)
        if (categories.findByNameIgnoreCase(category.getName().trim()).isPresent()) {
            binding.rejectValue("name", "dup", "Category already exists");
            return "categories/categoriesForm";
        }

        category.setName(category.getName().trim());
        categories.save(category);
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Category c = categories.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        model.addAttribute("category", c);
        return "categories/categoriesForm";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("category") Category category,
                         BindingResult binding) {
        if (binding.hasErrors()) return "categories/categoriesForm";

        category.setId(id);
        category.setName(category.getName().trim());
        categories.save(category);
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, org.springframework.web.servlet.mvc.support.RedirectAttributes ra) {
        try {
            Category category = categories.findById(id).orElse(null);
            if (category == null) {
                ra.addFlashAttribute("error", "Category not found");
                return "redirect:/categories";
            }
            
            String categoryName = category.getName();
            
            // Perform cascade deletion (admin can delete anything)
            categoryDeletionService.deleteCategoryAndAllRelatedData(id);
            
            ra.addFlashAttribute("success", "Category '" + categoryName + "' and all related data deleted successfully");
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Error deleting category: " + e.getMessage());
        }
        return "redirect:/categories";
    }
}
