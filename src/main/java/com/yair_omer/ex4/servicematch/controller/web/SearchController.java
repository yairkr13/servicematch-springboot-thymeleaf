package com.yair_omer.ex4.servicematch.controller.web;

import com.yair_omer.ex4.servicematch.model.Category;
import com.yair_omer.ex4.servicematch.model.ServiceRequest;
import com.yair_omer.ex4.servicematch.repo.CategoryRepository;
import com.yair_omer.ex4.servicematch.repo.ServiceRequestRepository;
import com.yair_omer.ex4.servicematch.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/search")
public class SearchController {
    
    @Autowired
    private ServiceRequestRepository serviceRequestRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private SessionService sessionService;
    
    @GetMapping
    public String searchRequests(@RequestParam(required = false) String q,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) String location,
                               @RequestParam(required = false) String deleted,
                               Model model) {
        
        // Add search term to session history
        if (q != null && !q.trim().isEmpty()) {
            sessionService.addSearchTerm(q);
            sessionService.setUserPreference("lastSearch", q);
        }
        
        // Store filter preferences in session
        if (categoryId != null) {
            sessionService.setUserPreference("preferredCategory", categoryId.toString());
        }
        if (location != null && !location.trim().isEmpty()) {
            sessionService.setUserPreference("preferredLocation", location);
        }
        
        // Perform search
        List<ServiceRequest> results;
        if (q != null && !q.trim().isEmpty()) {
            // Search by title or description
            results = serviceRequestRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                q.trim(), q.trim());
        } else {
            // Get all open requests
            results = serviceRequestRepository.findAllByStatusOrderByCreatedAtDesc(
                com.yair_omer.ex4.servicematch.model.RequestStatus.OPEN);
        }
        
        // Filter by category if specified
        if (categoryId != null) {
            results = results.stream()
                .filter(request -> request.getCategory() != null && 
                        request.getCategory().getId().equals(categoryId))
                .toList();
        }
        
        // Add search results to model
        model.addAttribute("results", results);
        model.addAttribute("searchQuery", q);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedLocation", location);
        model.addAttribute("categories", categoryRepository.findAll());
        
        // Add session data to model
        model.addAttribute("searchHistory", sessionService.getSearchHistory());
        model.addAttribute("recentRequests", sessionService.getRecentRequests());
        
        // Get user preferences from session
        model.addAttribute("lastSearch", sessionService.getUserPreference("lastSearch"));
        model.addAttribute("preferredCategory", sessionService.getUserPreference("preferredCategory"));
        model.addAttribute("preferredLocation", sessionService.getUserPreference("preferredLocation"));
        
        // Add deletion success message if present
        if ("true".equals(deleted)) {
            model.addAttribute("successMessage", "Request has been successfully deleted by admin");
        }
        
        return "search/searchResults";
    }
    
    @GetMapping("/clear-history")
    public String clearSearchHistory() {
        sessionService.clearSessionData();
        return "redirect:/search";
    }
}